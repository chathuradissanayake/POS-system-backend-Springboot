package com.pos.pos_system.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String company;
    private double price;
    private int quantity;

    @Column(unique = true)
    private String barcode;

    private String imageUrl;
}