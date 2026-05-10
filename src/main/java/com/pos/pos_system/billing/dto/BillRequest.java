package com.pos.pos_system.billing.dto;

import lombok.Data;
import java.util.List;

@Data
public class BillRequest {
    private List<BillItemRequest> items;
}