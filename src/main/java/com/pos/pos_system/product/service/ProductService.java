package com.pos.pos_system.product.service;

import com.pos.pos_system.product.entity.Product;
import com.pos.pos_system.product.repository.ProductRepository;
import com.pos.pos_system.product.dto.PosProductResponse;
import org.springframework.stereotype.Service;
import com.pos.pos_system.auth.entity.User;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public Product addProduct(Product product, User loggedInUser) {

        repo.findByBarcode(product.getBarcode())
                .ifPresent(existing -> {
                    throw new RuntimeException(
                            "Barcode already exists"
                    );
                });
        product.setAdmin(loggedInUser);
        return repo.save(product);
    }

    public List<Product> getProducts(User admin) {

        return repo.findByAdmin(admin);
    }

    public List<Product> getByCategory(String category, User admin) {
        return repo.findByCategoryAndAdmin(category, admin);
    }

    public List<String> getAllCategories(User admin) {
        return repo.findDistinctCategoriesByAdmin(admin);
    }

    public Product getByBarcode(String barcode) {
        return repo.findByBarcode(barcode)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product updateProduct(Long id, Product updated, User loggedInUser) {
        Product product = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(updated.getName());
        product.setCategory(updated.getCategory());
        product.setCompany(updated.getCompany());
        product.setPrice(updated.getPrice());
        product.setQuantity(updated.getQuantity());
        product.setBarcode(updated.getBarcode());
        product.setImageUrls(updated.getImageUrls());
        product.setAdmin(loggedInUser);

        return repo.save(product);
    }

    public void deleteProduct(Long id, User admin) {
        repo.deleteById(id);
    }


    public PosProductResponse scanBarcode(String barcode) {

        Product product = repo.findByBarcode(barcode)
                .orElseThrow(() ->
                        new RuntimeException("Product not found")
                );

        if (product.getQuantity() <= 0) {
            throw new RuntimeException(
                    "Product out of stock"
            );
        }

        PosProductResponse response = new PosProductResponse();

        response.setId(product.getId());
        response.setName(product.getName());
        response.setCategory(product.getCategory());
        response.setPrice(product.getPrice());
        response.setQuantity(product.getQuantity());
        response.setBarcode(product.getBarcode());
        response.setImageUrls(product.getImageUrls());

        return response;
    }
}