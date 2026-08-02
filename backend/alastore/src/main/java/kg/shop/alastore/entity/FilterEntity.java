package kg.shop.alastore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity(name = "Filter")
@Table(name = "filter")
@Getter
@Setter
public class FilterEntity extends DomainEntity {
    @Column(unique = true, nullable = false, columnDefinition = "char(36)")
    private String uuid;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "alias", length = 16)
    private String alias;
}