package com.pos.pos_system.billing.entity;

import com.fasterxml.jackson.annotation.*;
import com.pos.pos_system.product.entity.Product;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int quantity;
    private double price;

    @ManyToOne
    @JoinColumn(name = "bill_id")
    @JsonIgnore
    private Bill bill;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
}