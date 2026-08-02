package kg.shop.alastore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity(name = "CartItem")
@Table(
        name = "cart_item",
        uniqueConstraints = @UniqueConstraint(columnNames = {"cart_id", "product_id", "size_value"})
)
@Getter
@Setter
public class CartItemEntity extends DomainEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", referencedColumnName = "id", nullable = false)
    private CartEntity cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", referencedColumnName = "id", nullable = false)
    private ProductEntity product;

    @Column(name = "size_value", length = 16, nullable = false)
    private String size = "";

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "price_snapshot", nullable = false)
    private long priceSnapshot;

    public long getSubtotal() {
        return priceSnapshot * quantity;
    }
}