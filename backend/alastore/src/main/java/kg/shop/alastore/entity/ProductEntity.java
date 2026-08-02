package kg.shop.alastore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity(name = "Product")
@Table(name = "product")
@Getter
@Setter
public class ProductEntity extends DomainEntity {

    @Column(unique = true, nullable = false, columnDefinition = "char(36)")
    private String uuid;

    @Column(name = "article", unique = true, nullable = false)
    private String article;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "text", nullable = false)
    private String description;

    @Column(name = "sale_price", nullable = false)
    private long salePrice;

    @Column(name = "old_price")
    private Long oldPrice;

    @Column(name = "category", length = 64)
    private String category;

    @Column(name = "gender", nullable = false)
    private String gender = "unisex";

    @Column(name = "badge", length = 16)
    private String badge;

    @Column(name = "material", length = 256)
    private String material;

    @ElementCollection
    @CollectionTable(name = "product_image_urls", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    private List<String> imageUrls;

    @ElementCollection
    @CollectionTable(name = "product_sizes",
            joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "size_value", length = 16)
    private List<String> sizes;
}