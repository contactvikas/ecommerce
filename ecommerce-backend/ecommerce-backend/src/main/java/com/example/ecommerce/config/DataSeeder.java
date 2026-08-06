package com.example.ecommerce.config;

import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return; // already seeded
        }

        Category electronics = categoryRepository.save(new Category(null, "Electronics", "Gadgets and devices"));
        Category clothing = categoryRepository.save(new Category(null, "Clothing", "Apparel and fashion"));
        Category books = categoryRepository.save(new Category(null, "Books", "Fiction and non-fiction books"));

        saveProduct("Wireless Headphones", "Noise-cancelling over-ear headphones",
                new BigDecimal("2999.00"), 50, "https://example.com/img/headphones.jpg", electronics);
        saveProduct("Smartwatch", "Fitness tracking smartwatch",
                new BigDecimal("4999.00"), 30, "https://example.com/img/smartwatch.jpg", electronics);
        saveProduct("Cotton T-Shirt", "Comfortable everyday cotton t-shirt",
                new BigDecimal("499.00"), 100, "https://example.com/img/tshirt.jpg", clothing);
        saveProduct("Denim Jeans", "Classic fit denim jeans",
                new BigDecimal("1299.00"), 60, "https://example.com/img/jeans.jpg", clothing);
        saveProduct("The Pragmatic Programmer", "Software craftsmanship book",
                new BigDecimal("899.00"), 25, "https://example.com/img/pragprog.jpg", books);

        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("Store Admin");
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
        }

        System.out.println("=== Sample data seeded. Admin login -> username: admin / password: admin123 ===");
    }

    private void saveProduct(String name, String description, BigDecimal price,
                              int stockQuantity, String imageUrl, Category category) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(stockQuantity);
        product.setImageUrl(imageUrl);
        product.setCategory(category);
        productRepository.save(product);
    }
}
