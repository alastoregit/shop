package kg.shop.alastore.entity;

import jakarta.persistence.*;
import kg.shop.alastore.core.model.OrderStatus;
import lombok.Getter;
import lombok.Setter;

@Entity(name = "Order")
@Table(name = "`order`")
@Getter
@Setter
public class OrderEntity extends DomainEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private UserEntity user;

    @Column(nullable = false)
    private long totalPrice;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
}