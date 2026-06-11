package com.pos.pos_system.dashboard.dto;

import lombok.Data;

import java.util.List;

@Data
public class BranchDashboardResponse {

    private String branchName;

    private Double totalRevenue;

    private Long totalBills;

    private Double todayRevenue;

    private Long totalProducts;

    private Long totalCashiers;

    private List<LowStockResponse> lowStockProducts;
}