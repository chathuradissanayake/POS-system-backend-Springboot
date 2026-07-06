package com.pos.pos_system.product.repository;

import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.product.entity.Product;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.product.entity.ProductStatus;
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
    List<Product> findByCompanyAndStatusNot(
            Company company,
            ProductStatus status
    );

    // Get product by barcode inside a branch
    Optional<Product> findByBarcodeAndBranchAndStatusNot(
            String barcode,
            Branch branch,
            ProductStatus status
    );

    // Branch Manager / Cashier view
    List<Product> findByCompanyAndBranchAndStatusNot(
            Company company,
            Branch branch,
            ProductStatus status
    );

    // Category filtering (Admin)
    List<Product> findByCategoryAndCompanyAndStatusNot(
            String category,
            Company company,
            ProductStatus status
    );

    // Category filtering (Branch Manager / Cashier)
    List<Product> findByCategoryAndCompanyAndBranchAndStatusNot(
            String category,
            Company company,
            Branch branch,
            ProductStatus status
    );

    // Get product by id (exclude deleted)
    Optional<Product> findByIdAndStatusNot(
            Long id,
            ProductStatus status
    );


    Long countByBranch(Branch branch);

    Long countByCompany(Company company);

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