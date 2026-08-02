package kg.shop.alastore.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kg.shop.alastore.entity.UserEntity;
import kg.shop.alastore.repository.UserRepository;
import kg.shop.alastore.service.CartService;
import kg.shop.alastore.service.impl.CartServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "api/v1/cart", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "cart", description = "REST API для корзины")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(description = "Получить корзину пользователя")
    public ResponseEntity<CartServiceImpl.CartSummary> getCart(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        var cart = cartService.getOrCreateCart(userId(userDetails));
        return ResponseEntity.ok(cartService.buildSummary(cart));
    }

    @PostMapping("/items/{productId}")
    @Operation(description = "Изменить количество (delta = +1 / -1), с учётом размера")
    public ResponseEntity<CartServiceImpl.CartSummary> changeQty(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") int delta,
            @RequestParam(required = false, defaultValue = "") String size
    ) {
        var cart = cartService.addOrUpdateItem(userId(userDetails), productId, size, delta);
        return ResponseEntity.ok(cartService.buildSummary(cart));
    }

    @PutMapping("/items/{productId}")
    @Operation(description = "Установить точное количество для позиции (productId + size)")
    public ResponseEntity<CartServiceImpl.CartSummary> setQty(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId,
            @RequestParam int quantity,
            @RequestParam(required = false, defaultValue = "") String size
    ) {
        var cart = cartService.setItemQuantity(userId(userDetails), productId, size, quantity);
        return ResponseEntity.ok(cartService.buildSummary(cart));
    }

    @DeleteMapping("/items/{productId}")
    @Operation(description = "Удалить позицию (productId + size) из корзины")
    public ResponseEntity<CartServiceImpl.CartSummary> removeItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long productId,
            @RequestParam(required = false, defaultValue = "") String size
    ) {
        var cart = cartService.removeItem(userId(userDetails), productId, size);
        return ResponseEntity.ok(cartService.buildSummary(cart));
    }

    @DeleteMapping
    @Operation(description = "Очистить корзину")
    public ResponseEntity<Void> clearCart(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        cartService.clearCart(userId(userDetails));
        return ResponseEntity.noContent().build();
    }

    private Long userId(UserDetails userDetails) {
        if (userDetails == null) throw new RuntimeException("Необходима авторизация");
        return userRepository.findByPhone(userDetails.getUsername())
                .map(UserEntity::getId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
    }
}