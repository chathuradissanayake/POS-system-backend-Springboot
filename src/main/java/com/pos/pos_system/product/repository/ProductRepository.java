package com.pos.pos_system.product.repository;

import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.product.entity.Product;
import com.pos.pos_system.company.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import com.pos.pos_system.auth.entity.User;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // Barcode uniqueness inside a branch
    Optional<Product> findByBarcodeAndCompanyAndBranch(
            String barcode,
            Company company,
            Branch branch
    );

    // Admin view (all company products)
    List<Product> findByCompany(Company company);

    // Get product by barcode inside a branch
    Optional<Product> findByBarcodeAndBranch(
            String barcode,
            Branch branch
    );

    // Branch Manager / Cashier view
    List<Product> findByCompanyAndBranch(
            Company company,
            Branch branch
    );

    // Category filtering (Admin)
    List<Product> findByCategoryAndCompany(
            String category,
            Company company
    );

    // Category filtering (Branch Manager / Cashier)
    List<Product> findByCategoryAndCompanyAndBranch(
            String category,
            Company company,
            Branch branch
    );

    Long countByBranch(Branch branch);

    List<Product> findByBranchAndQuantityLessThan(
            Branch branch,
            Integer quantity
    );


    // Get all categories of company
    @Query("""
        SELECT DISTINCT p.category
        FROM Product p
        WHERE p.company = :company
    """)
    List<String> findDistinctCategoriesByCompany(
            Company company
    );

    Long countByCompany(Company company);

    // Low stock products in company
    List<Product> findByCompanyAndQuantityLessThan(
            Company company,
            Integer quantity
    );

    // Low stock products in branch
    List<Product> findByCompanyAndBranchAndQuantityLessThan(
            Company company,
            Branch branch,
            Integer quantity
    );

}