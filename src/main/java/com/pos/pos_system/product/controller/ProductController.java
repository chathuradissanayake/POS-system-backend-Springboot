package com.pos.pos_system.product.controller;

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

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Product addProduct(@RequestBody Product product, Authentication authentication) {
        User admin = (User) authentication.getPrincipal();
        return service.addProduct(product, admin);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping
    public List<Product> getAll(Authentication authentication ) {
        User user = (User) authentication.getPrincipal();
        return service.getProducts(user);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/barcode/{code}")
    public Product getByBarcode(@PathVariable String code) {
        return service.getByBarcode(code);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product product, Authentication authentication) {
        User admin = (User) authentication.getPrincipal();
        return service.updateProduct(id, product, admin);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, Authentication authentication) {
        User admin = (User) authentication.getPrincipal();
        service.deleteProduct(id, admin);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/scan/{barcode}")
    public PosProductResponse scanBarcode(
            @PathVariable String barcode
    ) {
        return service.scanBarcode(barcode);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/category/{category}")
    public List<Product> getByCategory(
            @PathVariable String category,
            Authentication authentication
    ) {
        User user =
                (User) authentication.getPrincipal();

        return service.getByCategory(category, user);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/categories")
    public List<String> getCategories(Authentication authentication) {

        User user =
                (User) authentication.getPrincipal();

        return service.getAllCategories(user);
    }
}