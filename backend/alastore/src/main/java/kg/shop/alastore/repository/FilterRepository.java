package kg.shop.alastore.repository;

import kg.shop.alastore.entity.FilterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FilterRepository extends JpaRepository<FilterEntity, Long> {
}