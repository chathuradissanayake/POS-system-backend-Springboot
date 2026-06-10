package com.pos.pos_system.dashboard.controller;

import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.dashboard.dto.BranchDashboardResponse;
import com.pos.pos_system.dashboard.dto.CompanyDashboardResponse;
import com.pos.pos_system.dashboard.dto.CashierDashboardResponse;
import com.pos.pos_system.dashboard.dto.LowStockResponse;
import com.pos.pos_system.dashboard.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService service;
    private final UserRepository userRepository;

    public DashboardController(DashboardService service,
                               UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    @GetMapping("/company")
    @PreAuthorize("hasRole('ADMIN')")
    public CompanyDashboardResponse getCompanyDashboard(Authentication auth) {

        User user = getUser(auth);

        return service.getCompanyDashboard(user);
    }

    @GetMapping("/branch")
    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER')"
    )
    public BranchDashboardResponse
    getBranchDashboard(Authentication auth) {

        User user = getUser(auth);

        return service.getBranchDashboard(user);
    }

    @GetMapping("/cashier")
    @PreAuthorize("hasRole('CASHIER')")
    public CashierDashboardResponse getCashierDashboard(Authentication auth) {

        User user = getUser(auth);

        return service.getCashierDashboard(user);
    }

    private User getUser(Authentication auth) {

        String email = auth.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}