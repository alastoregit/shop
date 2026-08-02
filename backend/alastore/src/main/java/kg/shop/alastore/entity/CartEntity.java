package kg.shop.alastore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity(name = "Cart")
@Table(name = "`cart`")
@Getter
@Setter
public class CartEntity extends DomainEntity {
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", unique = true, nullable = false)

    private UserEntity user;
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CartItemEntity> items = new ArrayList<>();

    public long getTotalPrice() {
        return items.stream()
                .mapToLong(item -> item.getProduct().getSalePrice() * item.getQuantity())
                .sum();
    }

    public int getTotalQuantity() {
        return items.stream().mapToInt(CartItemEntity::getQuantity).sum();
    }
}