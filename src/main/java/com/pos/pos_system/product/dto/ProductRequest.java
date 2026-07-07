package com.pos.pos_system.product.dto;
import lombok.Data;
import java.util.List;

@Data
public class ProductRequest {

    private String name;
    private String category;
    private String brand;
    private double price;
    private int quantity;
    private String barcode;
    private List<String> imageUrls;

    private Long branchId;
}
