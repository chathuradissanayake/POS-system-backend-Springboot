package com.pos.pos_system.dashboard.service;

import com.pos.pos_system.billing.repository.BillRepository;
import com.pos.pos_system.product.repository.ProductRepository;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.dashboard.dto.AdminDashboardResponse;
import com.pos.pos_system.dashboard.dto.CashierDashboardResponse;
import com.pos.pos_system.dashboard.dto.LowStockResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DashboardService {

    private final BillRepository billRepo;
    private final ProductRepository productRepo;

    public DashboardService(BillRepository billRepo, ProductRepository productRepo) {
        this.billRepo = billRepo;
        this.productRepo = productRepo;
    }

    // 👑 ADMIN DASHBOARD
    public AdminDashboardResponse getAdminDashboard(User admin) {

        AdminDashboardResponse res = new AdminDashboardResponse();

        double totalRevenue = billRepo.findAll()
                .stream()
                .filter(b -> b.getCashier().getCreatedBy().equals(admin))
                .mapToDouble(b -> b.getTotalAmount())
                .sum();

        long totalBills = billRepo.findAll()
                .stream()
                .filter(b -> b.getCashier().getCreatedBy().equals(admin))
                .count();

        double todayRevenue = billRepo.findAll()
                .stream()
                .filter(b -> b.getCreatedAt().toLocalDate()
                        .equals(LocalDateTime.now().toLocalDate()))
                .mapToDouble(b -> b.getTotalAmount())
                .sum();

        res.setTotalRevenue(totalRevenue);
        res.setTotalBills(totalBills);
        res.setTodayRevenue(todayRevenue);

        return res;
    }

    // 🧾 CASHIER DASHBOARD
    public CashierDashboardResponse getCashierDashboard(User cashier) {

        CashierDashboardResponse res = new CashierDashboardResponse();

        double totalRevenue = billRepo.findAll()
                .stream()
                .filter(b -> b.getCashier().equals(cashier))
                .mapToDouble(b -> b.getTotalAmount())
                .sum();

        long totalBills = billRepo.findAll()
                .stream()
                .filter(b -> b.getCashier().equals(cashier))
                .count();

        res.setTotalRevenue(totalRevenue);
        res.setTotalBills(totalBills);

        return res;
    }

    // 📦 LOW STOCK PRODUCTS
    public List<LowStockResponse> getLowStock() {

        return productRepo.findAll()
                .stream()
                .filter(p -> p.getQuantity() < 5)
                .map(p -> {
                    LowStockResponse r = new LowStockResponse();
                    r.setProductId(p.getId());
                    r.setName(p.getName());
                    r.setQuantity(p.getQuantity());
                    return r;
                })
                .toList();
    }
}