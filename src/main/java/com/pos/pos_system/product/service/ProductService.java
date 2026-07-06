package com.pos.pos_system.product.service;

import com.pos.pos_system.auth.entity.Role;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.branch.repository.BranchRepository;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.product.dto.PosProductResponse;
import com.pos.pos_system.product.dto.ProductRequest;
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

    public Product addProduct(ProductRequest request, User creator) {

        if (creator.getRole() != Role.ADMIN &&
                creator.getRole() != Role.BRANCH_MANAGER) {
            throw new RuntimeException("Not allowed");
        }

        Company company = creator.getCompany();
        Branch branch;

        // ✅ BRANCH MANAGER → AUTO ASSIGN
        if (creator.getRole() == Role.BRANCH_MANAGER) {

            branch = creator.getBranch();

            if (branch == null) {
                throw new RuntimeException("Branch manager has no branch");
            }
        }

        // ✅ ADMIN → MANUAL SELECTION
        else {

            if (request.getBranchId() == null) {
                throw new RuntimeException("Branch is required for admin");
            }

            branch = branchRepository.findById(request.getBranchId())
                    .orElseThrow(() -> new RuntimeException("Branch not found"));

            if (!branch.getCompany().getId().equals(company.getId())) {
                throw new RuntimeException("Invalid branch for company");
            }
        }

        Product product = new Product();
        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setBrand(request.getBrand());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setBarcode(request.getBarcode());
        product.setImageUrls(request.getImageUrls());

        product.setCompany(company);
        product.setBranch(branch);
        product.setCreatedBy(creator);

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

    // GET PRODUCT BY ID

    public Product getProductById(Long id, User user) {

        Product product = repo.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found")
                );

        if (user.getRole() == Role.SUPER_ADMIN) {
            return product;
        }

        // COMPANY LEVEL SECURITY CHECK
        if (!product.getCompany().getId()
                .equals(user.getCompany().getId())) {

            throw new RuntimeException("Unauthorized access");
        }

        // BRANCH LEVEL SAFETY (optional strict rule)
        if (user.getRole() == Role.BRANCH_MANAGER ||
                user.getRole() == Role.CASHIER) {

            if (product.getBranch() != null &&
                    !product.getBranch().getId().equals(user.getBranch().getId())) {

                throw new RuntimeException("Cannot access product outside your branch");
            }
        }

        return product;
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
            ProductRequest updated,
            User user
    ) {

        Product product = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getCompany().getId()
                .equals(user.getCompany().getId())) {
            throw new RuntimeException("Unauthorized access");
        }

        if (user.getRole() == Role.BRANCH_MANAGER &&
                !product.getBranch().getId().equals(user.getBranch().getId())) {
            throw new RuntimeException("Cannot update products outside your branch");
        }

        product.setName(updated.getName());
        product.setBrand(updated.getBrand());
        product.setCategory(updated.getCategory());
        product.setPrice(updated.getPrice());
        product.setQuantity(updated.getQuantity());
        product.setBarcode(updated.getBarcode());
        product.setImageUrls(updated.getImageUrls());

        // ⚠️ DO NOT allow branch change in update (important SaaS rule)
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