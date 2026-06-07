package com.pos.pos_system.product.service;

import com.pos.pos_system.auth.entity.Role;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.branch.repository.BranchRepository;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.product.dto.PosProductResponse;
import com.pos.pos_system.product.entity.Product;
import com.pos.pos_system.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repo;
    private final BranchRepository branchRepository;

    public ProductService(
            ProductRepository repo,
            BranchRepository branchRepository
    ) {
        this.repo = repo;
        this.branchRepository = branchRepository;
    }


    // CREATE PRODUCT

    public Product addProduct(
            Product product,
            User creator
    ) {

        if (creator.getRole() != Role.ADMIN &&
                creator.getRole() != Role.BRANCH_MANAGER) {

            throw new RuntimeException(
                    "Only ADMIN or BRANCH_MANAGER can create products"
            );
        }

        Company company = creator.getCompany();

        Branch branch;

        // BRANCH MANAGER
        if (creator.getRole() == Role.BRANCH_MANAGER) {

            branch = creator.getBranch();

            if (branch == null) {
                throw new RuntimeException(
                        "Branch manager has no branch assigned"
                );
            }
        }

        // ADMIN
        else {

            if (product.getBranch() == null) {
                throw new RuntimeException(
                        "Branch is required"
                );
            }

            branch = branchRepository.findById(product.getBranch().getId())
                    .orElseThrow(() -> new RuntimeException("Branch not found"));

            // NOW safe because fully loaded from DB
            if (branch.getCompany() == null ||
                    !branch.getCompany().getId().equals(company.getId())) {

                throw new RuntimeException("Invalid branch for this company");
            }
        }

        product.setCompany(company);
        product.setBranch(branch);
        product.setCreatedBy(creator);

        repo.findByBarcodeAndCompanyAndBranch(
                        product.getBarcode(),
                        company,
                        branch
                )
                .ifPresent(existing -> {
                    throw new RuntimeException(
                            "Barcode already exists in this branch"
                    );
                });

        return repo.save(product);
    }


    // GET PRODUCTS

    public List<Product> getProducts(User user) {

        if (user.getRole() == Role.ADMIN) {

            return repo.findByCompany(
                    user.getCompany()
            );
        }

        return repo.findByCompanyAndBranch(
                user.getCompany(),
                user.getBranch()
        );
    }


    // GET BY BARCODE

    public Product getByBarcode(
            String barcode,
            User user
    ) {

        Branch branch = user.getBranch();

        return repo.findByBarcodeAndBranch(
                        barcode,
                        branch
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product not found"
                        )
                );
    }


    // UPDATE PRODUCT

    public Product updateProduct(
            Long id,
            Product updated,
            User user
    ) {

        Product product = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product not found"
                        )
                );

        // Company check
        if (!product.getCompany().getId()
                .equals(user.getCompany().getId())) {

            throw new RuntimeException(
                    "Unauthorized access"
            );
        }

        // Branch manager restriction
        if (user.getRole() == Role.BRANCH_MANAGER &&
                !product.getBranch().getId()
                        .equals(user.getBranch().getId())) {

            throw new RuntimeException(
                    "Cannot update products outside your branch"
            );
        }

        product.setName(updated.getName());
        product.setBrand(updated.getBrand());
        product.setCategory(updated.getCategory());
        product.setPrice(updated.getPrice());
        product.setQuantity(updated.getQuantity());
        product.setBarcode(updated.getBarcode());
        product.setImageUrls(updated.getImageUrls());

        return repo.save(product);
    }


    // DELETE PRODUCT

    public void deleteProduct(
            Long id,
            User user
    ) {

        Product product = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product not found"
                        )
                );

        if (!product.getCompany().getId()
                .equals(user.getCompany().getId())) {

            throw new RuntimeException(
                    "Unauthorized access"
            );
        }

        if (user.getRole() == Role.BRANCH_MANAGER &&
                !product.getBranch().getId()
                        .equals(user.getBranch().getId())) {

            throw new RuntimeException(
                    "Cannot delete products outside your branch"
            );
        }

        repo.delete(product);
    }


    // CATEGORY FILTER

    public List<Product> getByCategory(
            String category,
            User user
    ) {

        if (user.getRole() == Role.ADMIN) {

            return repo.findByCategoryAndCompany(
                    category,
                    user.getCompany()
            );
        }

        return repo.findByCategoryAndCompanyAndBranch(
                category,
                user.getCompany(),
                user.getBranch()
        );
    }


    // ALL CATEGORIES

    public List<String> getAllCategories(
            User user
    ) {

        return repo.findDistinctCategoriesByCompany(
                user.getCompany()
        );
    }


    // BARCODE SCAN

    public PosProductResponse scanBarcode(
            String barcode,
            User user
    ) {

        Product product = getByBarcode(
                barcode,
                user
        );

        if (product.getQuantity() <= 0) {

            throw new RuntimeException(
                    "Product out of stock"
            );
        }

        PosProductResponse response =
                new PosProductResponse();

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