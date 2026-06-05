package com.pos.pos_system.dashboard.dto;

import lombok.Data;

@Data
public class CashierDashboardResponse {

    private String cashierName;

    private Long billsCreatedToday;

    private Double salesToday;
}