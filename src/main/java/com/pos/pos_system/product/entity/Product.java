package com.pos.pos_system.product.entity;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.company.entity.Company;
import jakarta.validation.constraints.*;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;




@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Product name is required")
    private String name;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Brand is required")
    private String brand;

    @Positive(message = "Price must be positive")
    private double price;

    @Min(value = 0, message = "Quantity cannot be negative")
    private int quantity;

    @NotBlank(message = "Barcode is required")
    private String barcode;

    @ElementCollection
    private List<String> imageUrls;

    @Enumerated(EnumType.STRING)
    private ProductStatus status = ProductStatus.ACTIVE;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
}