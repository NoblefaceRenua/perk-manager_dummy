package ca.youruniversity.perkmanager.repository;

import ca.youruniversity.perkmanager.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
