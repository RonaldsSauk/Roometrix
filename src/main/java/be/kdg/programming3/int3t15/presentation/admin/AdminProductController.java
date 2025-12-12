package be.kdg.programming3.int3t15.presentation.admin;

import be.kdg.programming3.int3t15.domain.Product;
import be.kdg.programming3.int3t15.domain.ProductBulletPoint;
import be.kdg.programming3.int3t15.domain.User;
import be.kdg.programming3.int3t15.repository.ProductBulletPointRepository;
import be.kdg.programming3.int3t15.service.ProductServiceImpl;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for product management in admin panel.
 * Handles CRUD operations for products and their bullet points.
 *
 */
@Controller
@Slf4j
@RequestMapping("/admin")
public class AdminProductController extends AdminBaseController {

    private final ProductServiceImpl productServiceImpl;
    private final ProductBulletPointRepository productBulletPointRepository;

    public AdminProductController(ProductServiceImpl productServiceImpl,
                                  ProductBulletPointRepository productBulletPointRepository) {
        this.productServiceImpl = productServiceImpl;
        this.productBulletPointRepository = productBulletPointRepository;
    }

    /**
     * Products Management Page - displays all products for CRUD operations.
     */
    @GetMapping("/products")
    public String showProductsPage(HttpSession session, Model model) {
        if (!checkAdmin(session, model)) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);
        List<Product> products = productServiceImpl.getAllProducts();
        model.addAttribute("products", products);
        model.addAttribute("user", user);

        log.info("Admin {} viewing product management with {} products", user.getEmail(), products.size());
        return "admin/admin-products";
    }

    /**
     * Create a new product.
     */
    @PostMapping("/products/create")
    public String createProduct(@RequestParam String title,
                                @RequestParam BigDecimal pricePerMonth,
                                @RequestParam(required = false) String shortDescription,
                                @RequestParam(required = false, defaultValue = "0") BigDecimal discount,
                                @RequestParam(defaultValue = "true") boolean active,
                                RedirectAttributes redirectAttributes,
                                HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);

        try {
            Product product = new Product(title, pricePerMonth, shortDescription);
            product.setActive(active);
            product.setDiscount(discount);
            productServiceImpl.saveProduct(product);

            redirectAttributes.addFlashAttribute("success", "Product '" + title + "' created successfully!");
            log.info("Admin {} created product: {}", user.getEmail(), title);
        } catch (Exception e) {
            log.error("Error creating product", e);
            redirectAttributes.addFlashAttribute("error", "Failed to create product: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Update an existing product.
     */
    @PostMapping("/products/update")
    public String updateProduct(@RequestParam Long productId,
                                @RequestParam String title,
                                @RequestParam BigDecimal pricePerMonth,
                                @RequestParam(required = false) String shortDescription,
                                @RequestParam(required = false, defaultValue = "0") BigDecimal discount,
                                @RequestParam(defaultValue = "true") boolean active,
                                RedirectAttributes redirectAttributes,
                                HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);

        try {
            Product product = productServiceImpl.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            product.setName(title);
            product.setBasePrice(pricePerMonth);
            product.setDescription(shortDescription);
            product.setDiscount(discount);
            product.setActive(active);

            productServiceImpl.saveProduct(product);

            redirectAttributes.addFlashAttribute("success", "Product '" + title + "' updated successfully!");
            log.info("Admin {} updated product: {}", user.getEmail(), title);
        } catch (Exception e) {
            log.error("Error updating product", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update product: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Delete a product.
     */
    @PostMapping("/products/delete")
    public String deleteProduct(@RequestParam Long productId,
                                RedirectAttributes redirectAttributes,
                                HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);

        try {
            Product product = productServiceImpl.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            String productTitle = product.getName();
            productServiceImpl.deleteProduct(productId);

            redirectAttributes.addFlashAttribute("success", "Product '" + productTitle + "' deleted successfully!");
            log.info("Admin {} deleted product: {}", user.getEmail(), productTitle);
        } catch (Exception e) {
            log.error("Error deleting product", e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete product: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Toggle product active status.
     */
    @PostMapping("/products/toggle-active")
    public String toggleProductActive(@RequestParam Long productId,
                                      RedirectAttributes redirectAttributes,
                                      HttpSession session) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);

        try {
            Product product = productServiceImpl.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            product.setActive(!product.isActive());
            productServiceImpl.saveProduct(product);

            String status = product.isActive() ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("success", "Product '" + product.getName() + "' " + status + "!");
            log.info("Admin {} {} product: {}", user.getEmail(), status, product.getName());
        } catch (Exception e) {
            log.error("Error toggling product active status", e);
            redirectAttributes.addFlashAttribute("error", "Failed to update product status: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Duplicate a product.
     */
    @PostMapping("/products/{id}/duplicate")
    public String duplicateProduct(@PathVariable Long id,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        if (!checkAdmin(session, new ExtendedModelMap())) {
            return "redirect:/login";
        }

        User user = getLoggedInUser(session);

        try {
            Product original = productServiceImpl.getProductById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            Product duplicate = new Product(
                original.getName() + " (Copy)",
                original.getBasePrice(),
                original.getDescription()
            );
            duplicate.setActive(original.isActive());
            duplicate.setDiscount(original.getDiscount());

            Product savedDuplicate = productServiceImpl.saveProduct(duplicate);

            // Copy bullet points
            if (original.getBulletPoints() != null && !original.getBulletPoints().isEmpty()) {
                for (ProductBulletPoint bp : original.getBulletPoints()) {
                    ProductBulletPoint newBp = new ProductBulletPoint(savedDuplicate, bp.getText(), bp.getDisplayOrder());
                    productBulletPointRepository.save(newBp);
                }
            }

            redirectAttributes.addFlashAttribute("success", "Product '" + original.getName() + "' duplicated successfully!");
            log.info("Admin {} duplicated product: {}", user.getEmail(), original.getName());
        } catch (Exception e) {
            log.error("Error duplicating product", e);
            redirectAttributes.addFlashAttribute("error", "Failed to duplicate product: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    // ==================== BULLET POINTS ====================

    /**
     * Add bullet point to product (AJAX).
     */
    @PostMapping("/products/bullet-points/add")
    @ResponseBody
    public Map<String, Object> addProductBulletPoint(@RequestBody Map<String, Object> payload,
                                                      HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        User user = getLoggedInUser(session);

        try {
            Long productId = Long.valueOf(payload.get("entityId").toString());
            String text = payload.get("text").toString();
            Integer displayOrder = payload.get("displayOrder") != null
                ? Integer.parseInt(payload.get("displayOrder").toString()) : 0;

            Product product = productServiceImpl.getProductById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));

            ProductBulletPoint bulletPoint = new ProductBulletPoint(product, text, displayOrder);
            ProductBulletPoint saved = productBulletPointRepository.save(bulletPoint);

            response.put("success", true);
            response.put("bulletPointId", saved.getId());
            response.put("message", "Bullet point added successfully");
            log.info("Admin {} added bullet point to product: {}", user.getEmail(), product.getName());
        } catch (Exception e) {
            log.error("Error adding bullet point", e);
            response.put("success", false);
            response.put("message", "Failed to add bullet point: " + e.getMessage());
        }

        return response;
    }

    /**
     * Delete bullet point from product (AJAX).
     */
    @PostMapping("/products/bullet-points/delete")
    @ResponseBody
    public Map<String, Object> deleteProductBulletPoint(@RequestBody Map<String, Object> payload,
                                                         HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        User user = getLoggedInUser(session);

        try {
            Long bulletPointId = Long.valueOf(payload.get("bulletPointId").toString());
            productBulletPointRepository.deleteById(bulletPointId);

            response.put("success", true);
            response.put("message", "Bullet point deleted successfully");
            log.info("Admin {} deleted product bullet point: {}", user.getEmail(), bulletPointId);
        } catch (Exception e) {
            log.error("Error deleting bullet point", e);
            response.put("success", false);
            response.put("message", "Failed to delete bullet point: " + e.getMessage());
        }

        return response;
    }

    /**
     * Get bullet points for a product (AJAX).
     */
    @GetMapping("/products/{id}/bullet-points")
    @ResponseBody
    public List<ProductBulletPoint> getProductBulletPoints(@PathVariable Long id) {
        Product product = productServiceImpl.getProductById(id).orElse(null);
        if (product != null) {
            return product.getBulletPoints();
        }
        return new ArrayList<>();
    }

    /**
     * Update bullet point order for a product (drag-and-drop).
     */
    @PostMapping("/products/bullet-points/reorder")
    @ResponseBody
    public Map<String, Object> reorderProductBulletPoints(@RequestBody Map<String, Object> payload,
                                                           HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        if (!checkAdmin(session, new ExtendedModelMap())) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response;
        }

        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> orderedItems = (List<Map<String, Object>>) payload.get("items");

            for (Map<String, Object> item : orderedItems) {
                Long bulletPointId = Long.valueOf(item.get("id").toString());
                Integer newOrder = Integer.valueOf(item.get("order").toString());

                productBulletPointRepository.findById(bulletPointId).ifPresent(bp -> {
                    bp.setDisplayOrder(newOrder);
                    productBulletPointRepository.save(bp);
                });
            }

            response.put("success", true);
            response.put("message", "Order updated successfully");
        } catch (Exception e) {
            log.error("Error reordering bullet points", e);
            response.put("success", false);
            response.put("message", "Failed to update order: " + e.getMessage());
        }

        return response;
    }
}

