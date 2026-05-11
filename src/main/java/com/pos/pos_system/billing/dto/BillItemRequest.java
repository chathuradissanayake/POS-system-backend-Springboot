package com.pos.pos_system.billing.dto;

import lombok.Data;

@Data
public class BillItemRequest {
    private Long productId;
    private int quantity;
}