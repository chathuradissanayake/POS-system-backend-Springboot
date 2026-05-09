package com.pos.pos_system.dto;

import lombok.Data;

@Data
public class BillItemRequest {
    private Long productId;
    private int quantity;
}