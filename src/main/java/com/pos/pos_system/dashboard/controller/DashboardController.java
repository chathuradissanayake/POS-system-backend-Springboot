package com.pos.pos_system.dashboard.controller;

import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.dashboard.dto.AdminDashboardResponse;
import com.pos.pos_system.dashboard.dto.CashierDashboardResponse;
import com.pos.pos_system.dashboard.dto.LowStockResponse;
import com.pos.pos_system.dashboard.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    // 👑 ADMIN DASHBOARD
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public AdminDashboardResponse adminDashboard(Authentication auth) {

        User admin = (User) auth.getPrincipal();
        return service.getAdminDashboard(admin);
    }

    // 🧾 CASHIER DASHBOARD
    @PreAuthorize("hasRole('CASHIER')")
    @GetMapping("/cashier")
    public CashierDashboardResponse cashierDashboard(Authentication auth) {

        User cashier = (User) auth.getPrincipal();
        return service.getCashierDashboard(cashier);
    }

    // 📦 LOW STOCK (ADMIN ONLY)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/low-stock")
    public List<LowStockResponse> lowStock() {
        return service.getLowStock();
    }
}