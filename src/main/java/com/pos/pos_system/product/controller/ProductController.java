package com.pos.pos_system.product.controller;

import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.auth.util.AuthUtil;
import com.pos.pos_system.product.entity.Product;
import com.pos.pos_system.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;
import com.pos.pos_system.product.dto.PosProductResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;


import java.util.List;
import org.springframework.security.core.Authentication;
import com.pos.pos_system.auth.entity.User;

@Tag(
        name = "Product Management",
        description = "APIs for managing products within a company (Admin & Cashier access)"
)
@RestController
@RequestMapping("/products")
@CrossOrigin
public class ProductController {

    private final ProductService service;
    private final UserRepository userRepository;
    private final AuthUtil authUtil;

    public ProductController(ProductService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
        this.authUtil = new AuthUtil(userRepository);

    }

    @PreAuthorize("hasRole('ADMIN')")

    @Operation(
            summary = "Create Product",
            description = "Allows ADMIN to create a new product under their company. Product is automatically assigned to logged-in admin's company."
    )
    @PostMapping
    public Product addProduct(@RequestBody Product product, Authentication authentication) {

        String email = authentication.getName();

        User admin = authUtil.getCurrentUser(authentication);

        return service.addProduct(product, admin);
    }


    @Operation(
            summary = "Get All Products",
            description = "Returns all products belonging to the logged-in user's company (ADMIN/CASHIER)."
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping
    public List<Product> getAll(Authentication authentication) {

        String email = authentication.getName();

        User user = authUtil.getCurrentUser(authentication);

        return service.getProducts(user);
    }


    @Operation(
            summary = "Get Product by Barcode",
            description = "Fetch product details using barcode scanning (used in POS cashier system)."
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/barcode/{code}")
    public Product getByBarcode(@PathVariable String code,
                                Authentication authentication) {

        User user = authUtil.getCurrentUser(authentication);

        return service.getByBarcode(code, user);
    }


    @Operation(
            summary = "Update Product",
            description = "Update product details. Only ADMIN can update products within their company."
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id,
                          @RequestBody Product product,
                          Authentication authentication) {

        String email = authentication.getName();

        User admin = authUtil.getCurrentUser(authentication);

        return service.updateProduct(id, product, admin);
    }

    @Operation(
            summary = "Delete Product",
            description = "Soft or hard delete product (based on implementation). Restricted to ADMIN only."
    )
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id,
                       Authentication authentication) {

        String email = authentication.getName();

        User admin = authUtil.getCurrentUser(authentication);

        service.deleteProduct(id, admin);
    }

    @Operation(
            summary = "Scan Product Barcode",
            description = "Simulates scanning a product's barcode at the POS. Returns product details if found. Accessible by both ADMIN and CASHIER."
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/scan/{barcode}")
    public PosProductResponse scanBarcode(@PathVariable String barcode,
                                          Authentication authentication) {

        User user = authUtil.getCurrentUser(authentication);

        return service.scanBarcode(barcode, user);
    }

    @Operation(
            summary = "Get Products by Category",
            description = "Returns products filtered by category for the logged-in user's company. Accessible by both ADMIN and CASHIER."
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/category/{category}")
    public List<Product> getByCategory(@PathVariable String category,
                                       Authentication authentication) {

        String email = authentication.getName();

        User user = authUtil.getCurrentUser(authentication);

        return service.getByCategory(category, user);
    }

    @Operation(
            summary = "Get All Categories",
            description = "Returns distinct product categories for the logged-in company."
    )
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @GetMapping("/categories")
    public List<String> getCategories(Authentication authentication) {

        String email = authentication.getName();

        User user = authUtil.getCurrentUser(authentication);

        return service.getAllCategories(user);
    }
}