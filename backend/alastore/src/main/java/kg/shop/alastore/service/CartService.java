package kg.shop.alastore.service;

import kg.shop.alastore.entity.CartEntity;
import kg.shop.alastore.service.impl.CartServiceImpl;

public interface CartService {
    CartEntity getOrCreateCart(Long userId);
    CartEntity addOrUpdateItem(Long userId, Long productId, String size, int delta);
    CartEntity setItemQuantity(Long userId, Long productId, String size, int quantity);
    CartEntity removeItem(Long userId, Long productId, String size);
    CartEntity mergeCarts(Long targetUserId, CartEntity guestCart);
    void clearCart(Long userId);
    CartServiceImpl.CartSummary buildSummary(CartEntity cart);
}