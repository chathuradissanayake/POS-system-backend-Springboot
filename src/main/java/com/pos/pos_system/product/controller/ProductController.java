package com.pos.pos_system.product.controller;

import com.pos.pos_system.product.entity.Product;
import com.pos.pos_system.product.service.ProductService;
import org.springframework.web.bind.annotation.*;
import com.pos.pos_system.product.dto.PosProductResponse;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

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
    public Product addProduct(@RequestBody Product product) {
        return service.addProduct(product);
    }

    @GetMapping
    public List<Product> getAll() {
        return service.getAllProducts();
    }

    @GetMapping("/barcode/{code}")
    public Product getByBarcode(@PathVariable String code) {
        return service.getByBarcode(code);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product product) {
        return service.updateProduct(id, product);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deleteProduct(id);
    }

    @GetMapping("/scan/{barcode}")
    public PosProductResponse scanBarcode(
            @PathVariable String barcode
    ) {
        return service.scanBarcode(barcode);
    }
}