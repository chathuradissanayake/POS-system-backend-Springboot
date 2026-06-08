package com.pos.pos_system.billing.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BillResponse {

    private Long id;

    private String invoiceNumber;

    private double totalAmount;

    private LocalDateTime createdAt;

    private String companyId;

    private String branchCode;

    private CashierResponse cashier;

    private List<BillItemResponse> items;
}