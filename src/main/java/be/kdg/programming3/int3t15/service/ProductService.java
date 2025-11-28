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
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Get all active products for display in the store
     * @return List of active products
     */
    @Transactional(readOnly = true)
    public List<Product> getAllActiveProducts() {
        log.info("Fetching all active products");
        return productRepository.findByActiveTrue();
    }

    /**
     * Get all products (including inactive) - for admin panel
     * @return List of all products
     */
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll();
    }

    /**
     * Get a product by ID
     * @param id Product ID
     * @return Optional containing the product if found
     */
    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    /**
     * Save or update a product
     * @param product Product to save
     * @return Saved product
     */
    public Product saveProduct(Product product) {
        log.info("Saving product: {}", product.getTitle());
        return productRepository.save(product);
    }

    /**
     * Delete a product by ID
     * @param id Product ID
     */
    public void deleteProduct(Long id) {
        log.info("Deleting product with id: {}", id);
        productRepository.deleteById(id);
    }

    /**
     * Get product icon/emoji based on product title
     * @param title Product title
     * @return Emoji icon
     */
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

