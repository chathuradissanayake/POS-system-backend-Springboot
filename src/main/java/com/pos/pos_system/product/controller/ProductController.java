package com.pos.pos_system.product.controller;

import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.product.dto.PosProductResponse;
import com.pos.pos_system.product.dto.ProductRequest;
import com.pos.pos_system.product.dto.ProductStatusRequest;
import com.pos.pos_system.product.entity.Product;
import com.pos.pos_system.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;



import java.util.List;

@RestController
@RequestMapping("/products")
@CrossOrigin
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final UserRepository userRepository;

    private User getLoggedInUser(Authentication authentication) {

        return userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }


    // CREATE PRODUCT

    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER')")
    @PostMapping
    public Product addProduct(
            @RequestBody ProductRequest request,
            Authentication authentication
    ) {
        return productService.addProduct(
                request,
                getLoggedInUser(authentication)
        );
    }


    // GET PRODUCTS

    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER','CASHIER')")
    @GetMapping
    public List<Product> getAll(
            Authentication authentication
    ) {

        return productService.getProducts(
                getLoggedInUser(authentication)
        );
    }


    // GET PRODUCT BY BARCODE

    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER','CASHIER')")
    @GetMapping("/barcode/{barcode}")
    public Product getByBarcode(
            @PathVariable String barcode,
            Authentication authentication
    ) {

        return productService.getByBarcode(
                barcode,
                getLoggedInUser(authentication)
        );
    }

    // GET PRODUCT BY ID

    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','BRANCH_MANAGER','CASHIER')")
    @GetMapping("/{id}")
    public Product getById(
            @PathVariable Long id,
            Authentication authentication
    ) {

        return productService.getProductById(
                id,
                getLoggedInUser(authentication)
        );
    }


    // UPDATE PRODUCT

    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER')")
    @PutMapping("/{id}")
    public Product update(
            @PathVariable Long id,
            @RequestBody ProductRequest request,
            Authentication authentication
    ) {
        return productService.updateProduct(
                id,
                request,
                getLoggedInUser(authentication)
        );
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','BRANCH_MANAGER')")
    public Product updateStatus(
            @PathVariable Long id,
            @RequestBody ProductStatusRequest request,
            Authentication authentication
    ) {

        return productService.updateProductStatus(
                id,
                request,
                getLoggedInUser(authentication)
        );
    }


    // DELETE PRODUCT

    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER')")
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable Long id,
            Authentication authentication
    ) {

        productService.deleteProduct(
                id,
                getLoggedInUser(authentication)
        );
    }


    // POS BARCODE SCAN

    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER','CASHIER')")
    @GetMapping("/scan/{barcode}")
    public PosProductResponse scanBarcode(
            @PathVariable String barcode,
            Authentication authentication
    ) {

        return productService.scanBarcode(
                barcode,
                getLoggedInUser(authentication)
        );
    }


    // PRODUCTS BY CATEGORY

    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER','CASHIER')")
    @GetMapping("/category/{category}")
    public List<Product> getByCategory(
            @PathVariable String category,
            Authentication authentication
    ) {

        return productService.getByCategory(
                category,
                getLoggedInUser(authentication)
        );
    }


    // ALL CATEGORIES

    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER','CASHIER')")
    @GetMapping("/categories")
    public List<String> getCategories(
            Authentication authentication
    ) {

        return productService.getAllCategories(
                getLoggedInUser(authentication)
        );
    }
}