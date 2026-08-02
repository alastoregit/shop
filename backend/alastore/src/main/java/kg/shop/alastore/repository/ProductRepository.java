package kg.shop.alastore.repository;

import kg.shop.alastore.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

    List<ProductEntity> findAllByCategoryIgnoreCase(String category);

    @Query("""
        SELECT p FROM Product p
        WHERE p.deletedAt IS NULL
          AND (:category IS NULL OR LOWER(p.category) = LOWER(:category))
          AND (:gender   IS NULL OR LOWER(p.gender) = LOWER(:gender) OR LOWER(p.gender) = 'unisex')
          AND (:search   IS NULL
               OR LOWER(p.name)        LIKE LOWER(CONCAT('%',:search,'%'))
               OR LOWER(p.description) LIKE LOWER(CONCAT('%',:search,'%')))
        ORDER BY p.createdAt DESC
        """)
    Page<ProductEntity> findFiltered(
            @Param("category") String category,
            @Param("gender")   String gender,
            @Param("search")   String search,
            Pageable pageable
    );
}