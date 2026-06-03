package com.pos.pos_system.product.controller;

import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.product.entity.Product;
import com.pos.pos_system.product.service.ProductService;
import org.springframework.web.bind.annotation.*;
import com.pos.pos_system.product.dto.PosProductResponse;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import org.springframework.security.core.Authentication;
import com.pos.pos_system.auth.entity.User;

@RestController
@RequestMapping("/products")
@CrossOrigin
public class ProductController {

    private final ProductService service;
    private final UserRepository userRepository;

    public ProductController(ProductService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Product addProduct(@RequestBody Product product, Authentication authentication) {

        String email = authentication.getName();

        User admin = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return service.addProduct(product, admin);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping
    public List<Product> getAll(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return service.getProducts(user);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/barcode/{code}")
    public Product getByBarcode(@PathVariable String code,
                                Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return service.getByBarcode(code, user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id,
                          @RequestBody Product product,
                          Authentication authentication) {

        String email = authentication.getName();

        User admin = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return service.updateProduct(id, product, admin);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id,
                       Authentication authentication) {

        String email = authentication.getName();

        User admin = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        service.deleteProduct(id, admin);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/scan/{barcode}")
    public PosProductResponse scanBarcode(@PathVariable String barcode,
                                          Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();

        return service.scanBarcode(barcode, user);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/category/{category}")
    public List<Product> getByCategory(@PathVariable String category,
                                       Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return service.getByCategory(category, user);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/categories")
    public List<String> getCategories(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return service.getAllCategories(user);
    }
}