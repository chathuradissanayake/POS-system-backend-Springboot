package com.pos.pos_system.billing.dto.response;

import lombok.Data;

@Data
public class ProductSummaryResponse {

    private Long id;

    private String name;

    private String barcode;

    private String brand;
}