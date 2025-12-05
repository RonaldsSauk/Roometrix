package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    /**
     * Get all active products for display in the store
     * @return List of active products
     */
    List<Product> getAllActiveProducts();

    /**
     * Get all products (including inactive) - for admin panel
     * @return List of all products
     */
    List<Product> getAllProducts();

    /**
     * Get a product by ID
     * @param id Product ID
     * @return Optional containing the product if found
     */
    Optional<Product> getProductById(Long id);
    /**
     * Save or update a product
     * @param product Product to save
     * @return Saved product
     */
    Product saveProduct(Product product);

    /**
     * Delete a product by ID
     * @param id Product ID
     */
    void deleteProduct(Long id);

    /**
     * Get product icon/emoji based on product title
     * @param title Product title
     * @return Emoji icon
     */
    String getProductIcon(String title);
}
