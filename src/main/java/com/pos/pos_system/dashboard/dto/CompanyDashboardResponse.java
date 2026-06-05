package com.pos.pos_system.dashboard.dto;

import lombok.Data;

import java.util.List;

@Data
public class CompanyDashboardResponse {

    private Long totalProducts;

    private Long totalBills;

    private Double totalRevenue;

    private Double todayRevenue;

    private Long totalCashiers;

    private List<LowStockResponse> lowStockProducts;
}