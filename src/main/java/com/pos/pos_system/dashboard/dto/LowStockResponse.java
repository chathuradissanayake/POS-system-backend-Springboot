package com.pos.pos_system.dashboard.dto;

import lombok.Data;

@Data
public class LowStockResponse {

    private Long productId;
    private String name;
    private int quantity;
}