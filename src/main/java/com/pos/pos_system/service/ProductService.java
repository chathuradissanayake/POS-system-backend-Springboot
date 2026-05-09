package com.pos.pos_system.service;

import com.pos.pos_system.entity.Product;
import com.pos.pos_system.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public Product addProduct(Product product) {
        return repo.save(product);
    }

    public List<Product> getAllProducts() {
        return repo.findAll();
    }

    public Product getByBarcode(String barcode) {
        return repo.findByBarcode(barcode)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product updateProduct(Long id, Product updated) {
        Product product = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));



        product.setName(updated.getName());
        product.setCompany(updated.getCompany());
        product.setPrice(updated.getPrice());
        product.setQuantity(updated.getQuantity());
        product.setBarcode(updated.getBarcode());
        product.setImageUrl(updated.getImageUrl());

        return repo.save(product);
    }

    public void deleteProduct(Long id) {
        repo.deleteById(id);
    }
}