package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing products in the store
 */
@Service
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<Product> getAllActiveProducts() {
        log.info("Fetching all active products sorted by price");
        return productRepository.findByActiveTrueOrderByBasePriceAsc();
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        log.info("Fetching all products with bullet points");
        return productRepository.findAllWithBulletPoints();
    }

    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long id) {
        return productRepository.findByIdWithBulletPoints(id);
    }

    public Product saveProduct(Product product) {
        log.info("Saving product: {}", product.getName());
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        log.info("Deleting product with id: {}", id);
        productRepository.deleteById(id);
    }

    public String getProductIcon(String title) {
        String lowerTitle = title.toLowerCase();

        if (lowerTitle.contains("multi-sensor") || lowerTitle.contains("pro")) {
            return "📟";
        } else if (lowerTitle.contains("occupancy") || lowerTitle.contains("people")) {
            return "👥";
        } else if (lowerTitle.contains("co2") || lowerTitle.contains("co₂") || lowerTitle.contains("air quality")) {
            return "🌫️";
        } else if (lowerTitle.contains("temperature") || lowerTitle.contains("humidity")) {
            return "🌡️";
        } else if (lowerTitle.contains("noise") || lowerTitle.contains("acoustic") || lowerTitle.contains("sound")) {
            return "🔊";
        } else if (lowerTitle.contains("gateway") || lowerTitle.contains("hub")) {
            return "📡";
        } else if (lowerTitle.contains("sensor")) {
            return "📊";
        } else {
            return "🔌"; // Default icon for other products
        }
    }
}

