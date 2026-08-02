package kg.shop.alastore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "ProductAttribute")
@Table(name = "product_attribute")
@Getter
@Setter
@NoArgsConstructor
public class ProductAttributeEntity extends DomainEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", referencedColumnName = "id", unique = true, nullable = false)
    private ProductEntity product;

    @Column(name = "category")
    private Long category;
    @Column(name = "topic")
    private Long topic;
    @Column(name = "material")
    private Long material;
    @Column(name = "size")
    private Long size;
    @Column(name = "minCount")
    private Long minCount;

    public ProductAttributeEntity(ProductEntity product) {
        this.product = product;
    }
}