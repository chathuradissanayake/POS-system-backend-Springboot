package com.pos.pos_system.product.repository;

import com.pos.pos_system.product.entity.Product;
import com.pos.pos_system.company.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import com.pos.pos_system.auth.entity.User;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByBarcodeAndCompany(String barcode, Company company);
    List<Product> findByCompany(Company company);
    List<Product> findByCategoryAndCompany(String category, Company company);
    List<Product> findByAdmin(User admin);
    List<Product> findByQuantityLessThan(int quantity);
    List<Product> findByCategoryAndAdmin(String category, User admin);

    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.admin = :admin")
    List<String> findDistinctCategoriesByAdmin(User admin);

    Long countByCompany(Company company);
    List<Product> findByCompanyAndQuantityLessThan(Company company, Integer quantity);
}