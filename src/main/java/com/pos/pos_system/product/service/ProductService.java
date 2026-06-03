package com.pos.pos_system.product.service;

import com.pos.pos_system.company.entity.Company;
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

    public Product addProduct(Product product, User user) {

        Company company = user.getCompany();

        product.setCompany(company);
        product.setAdmin(user);

        repo.findByBarcodeAndCompany(product.getBarcode(), company)
                .ifPresent(p -> {
                    throw new RuntimeException("Barcode already exists in this company");
                });

        return repo.save(product);
    }

    public List<Product> getProducts(User user) {
        return repo.findByCompany(user.getCompany());
    }

    public List<Product> getByCategory(String category, User user) {
        return repo.findByCategoryAndCompany(category, user.getCompany());
    }

    public List<String> getAllCategories(User admin) {
        return repo.findDistinctCategoriesByAdmin(admin);
    }

    public Product getByBarcode(String barcode, User user) {
        return repo.findByBarcodeAndCompany(barcode, user.getCompany())
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product updateProduct(Long id, Product updated, User user) {

        Product product = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getCompany().getId().equals(user.getCompany().getId())) {
            throw new RuntimeException("Unauthorized access");
        }

        product.setName(updated.getName());
        product.setBrand(updated.getBrand());
        product.setPrice(updated.getPrice());
        product.setQuantity(updated.getQuantity());
        product.setBarcode(updated.getBarcode());
        product.setCategory(updated.getCategory());
        product.setImageUrls(updated.getImageUrls());

        return repo.save(product);
    }

    public void deleteProduct(Long id, User user) {

        Product product = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getCompany().getId().equals(user.getCompany().getId())) {
            throw new RuntimeException("Unauthorized access");
        }

        repo.delete(product);
    }


    public PosProductResponse scanBarcode(String barcode, User user) {

        Product product = repo.findByBarcodeAndCompany(barcode, user.getCompany())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getQuantity() <= 0) {
            throw new RuntimeException("Product out of stock");
        }

        PosProductResponse response = new PosProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setCategory(product.getCategory());
        response.setBrand(product.getBrand());
        response.setPrice(product.getPrice());
        response.setQuantity(product.getQuantity());
        response.setBarcode(product.getBarcode());
        response.setImageUrls(product.getImageUrls());

        return response;
    }
}