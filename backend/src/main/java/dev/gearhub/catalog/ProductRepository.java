package dev.gearhub.catalog;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, UUID> {
  java.util.Optional<Product> findBySlug(String slug);
}
