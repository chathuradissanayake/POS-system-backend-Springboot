package com.pos.pos_system.billing.dto.response;

import lombok.Data;

@Data
public class BillItemResponse {

    private Long id;

    private Integer quantity;

    private Double price;

    private ProductSummaryResponse product;
}