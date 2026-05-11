package com.pos.pos_system.product.repository;

import com.pos.pos_system.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import com.pos.pos_system.auth.entity.User;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByBarcode(String barcode);
    List<Product> findByAdmin(User admin);
    List<Product> findByQuantityLessThan(int quantity);
}