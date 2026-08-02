package kg.shop.alastore.service.impl;

import kg.shop.alastore.entity.CartEntity;
import kg.shop.alastore.entity.CartItemEntity;
import kg.shop.alastore.entity.ProductEntity;
import kg.shop.alastore.entity.UserEntity;
import kg.shop.alastore.repository.CartItemRepository;
import kg.shop.alastore.repository.CartRepository;
import kg.shop.alastore.repository.ProductRepository;
import kg.shop.alastore.repository.UserRepository;
import kg.shop.alastore.response.CartItemResponse;
import kg.shop.alastore.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartEntity getOrCreateCart(Long userId) {
        return cartRepository.findByUserIdWithItems(userId)
                .orElseGet(() -> {
                    UserEntity user = userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException("User not found: " + userId));
                    CartEntity cart = new CartEntity();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    public CartEntity addOrUpdateItem(Long userId, Long productId, String size, int delta) {
        if (delta == 0) throw new IllegalArgumentException("delta не может быть 0");

        String sz = normalizeSize(size);
        CartEntity cart = getOrCreateCart(userId);
        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));
        validateSize(product, sz);

        CartItemEntity item = cartItemRepository
                .findByCartIdAndProductIdAndSize(cart.getId(), productId, sz)
                .orElseGet(() -> {
                    CartItemEntity newItem = new CartItemEntity();
                    newItem.setCart(cart);
                    newItem.setProduct(product);
                    newItem.setSize(sz);
                    newItem.setPriceSnapshot(product.getSalePrice());
                    newItem.setQuantity(0);
                    cart.getItems().add(newItem);
                    return newItem;
                });

        int newQty = item.getQuantity() + delta;

        if (newQty <= 0) {
            cart.getItems().remove(item);
            if (item.getId() != null) {
                cartItemRepository.delete(item);
            }
        } else {
            item.setQuantity(newQty);
        }

        return cartRepository.save(cart);
    }

    public CartEntity setItemQuantity(Long userId, Long productId, String size, int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("quantity не может быть отрицательным");

        String sz = normalizeSize(size);
        CartEntity cart = getOrCreateCart(userId);

        if (quantity == 0) {
            removeItem(userId, productId, sz);
            return getOrCreateCart(userId);
        }

        ProductEntity product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));
        validateSize(product, sz);

        CartItemEntity item = cartItemRepository
                .findByCartIdAndProductIdAndSize(cart.getId(), productId, sz)
                .orElseGet(() -> {
                    CartItemEntity newItem = new CartItemEntity();
                    newItem.setCart(cart);
                    newItem.setProduct(product);
                    newItem.setSize(sz);
                    newItem.setPriceSnapshot(product.getSalePrice());
                    newItem.setQuantity(0);
                    cart.getItems().add(newItem);
                    return newItem;
                });

        item.setQuantity(quantity);
        return cartRepository.save(cart);
    }

    public CartEntity removeItem(Long userId, Long productId, String size) {
        String sz = normalizeSize(size);
        CartEntity cart = getOrCreateCart(userId);
        cart.getItems().removeIf(item ->
                item.getProduct().getId().equals(productId) && sz.equals(item.getSize()));
        cartItemRepository.findByCartIdAndProductIdAndSize(cart.getId(), productId, sz)
                .ifPresent(cartItemRepository::delete);
        return cartRepository.save(cart);
    }

    @Transactional
    public CartEntity mergeCarts(Long targetUserId, CartEntity guestCart) {
        if (guestCart == null || guestCart.getItems() == null) {
            return getOrCreateCart(targetUserId);
        }

        for (CartItemEntity guestItem : guestCart.getItems()) {
            if (guestItem.getProduct() != null) {
                addOrUpdateItem(targetUserId,
                        guestItem.getProduct().getId(),
                        guestItem.getSize(),
                        guestItem.getQuantity());
            }
        }

        return getOrCreateCart(targetUserId);
    }

    public void clearCart(Long userId) {
        CartEntity cart = getOrCreateCart(userId);
        cartItemRepository.deleteAllByCartId(cart.getId());
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    public CartSummary buildSummary(CartEntity cart) {
        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(item -> CartItemResponse.builder()
                        .productId(item.getProduct().getId())
                        .productUuid(item.getProduct().getUuid())
                        .productName(item.getProduct().getName())
                        .imageUrl(getFirstImage(item.getProduct()))
                        .size(item.getSize())
                        .priceSnapshot(item.getPriceSnapshot())
                        .currentPrice(item.getProduct().getSalePrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        long totalPrice = itemResponses.stream().mapToLong(CartItemResponse::getSubtotal).sum();
        int totalQuantity = itemResponses.stream().mapToInt(CartItemResponse::getQuantity).sum();

        return new CartSummary(cart.getId(), itemResponses, totalQuantity, totalPrice);
    }

    private String getFirstImage(ProductEntity product) {
        List<String> urls = product.getImageUrls();
        return (urls != null && !urls.isEmpty()) ? urls.get(0) : null;
    }

    private void validateSize(ProductEntity product, String size) {
        if (size == null || size.isEmpty()) return;
        List<String> sizes = product.getSizes();
        if (sizes != null && !sizes.isEmpty() && !sizes.contains(size)) {
            throw new IllegalArgumentException("Недопустимый размер: " + size);
        }
    }

    private String normalizeSize(String size) {
        return size == null ? "" : size.trim();
    }

    public record CartSummary(
            Long cartId,
            List<CartItemResponse> items,
            int totalQuantity,
            long totalPrice
    ) {}
}