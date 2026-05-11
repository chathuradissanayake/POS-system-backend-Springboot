package com.pos.pos_system.dashboard.dto;

import lombok.Data;

@Data
public class AdminDashboardResponse {

    private double totalRevenue;
    private long totalBills;
    private double todayRevenue;
}