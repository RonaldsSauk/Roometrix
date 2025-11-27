package be.kdg.programming3.int3t15.repository;

import be.kdg.programming3.int3t15.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrue();
    List<Product> findByActiveFalse();
}

