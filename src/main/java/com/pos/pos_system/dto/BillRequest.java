package com.pos.pos_system.dto;

import lombok.Data;
import java.util.List;

@Data
public class BillRequest {
    private List<BillItemRequest> items;
}