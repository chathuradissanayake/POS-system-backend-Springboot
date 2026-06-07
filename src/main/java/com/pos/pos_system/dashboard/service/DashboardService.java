package com.pos.pos_system.dashboard.service;

import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.billing.repository.BillRepository;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.dashboard.dto.CashierDashboardResponse;
import com.pos.pos_system.dashboard.dto.CompanyDashboardResponse;
import com.pos.pos_system.dashboard.dto.LowStockResponse;
import com.pos.pos_system.product.repository.ProductRepository;
import com.pos.pos_system.auth.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DashboardService {

    private final BillRepository billRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    public DashboardService(
            BillRepository billRepo,
            ProductRepository productRepo,
            UserRepository userRepo
    ) {
        this.billRepo = billRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
    }

    // 🏢 COMPANY DASHBOARD
    public CompanyDashboardResponse getCompanyDashboard(User user) {

        Company company = user.getCompany();

        CompanyDashboardResponse res =
                new CompanyDashboardResponse();

        Double totalRevenue =
                billRepo.getTotalRevenueByCompany(company);

        Long totalBills =
                billRepo.getTotalBillsByCompany(company);

        Double todayRevenue =
                billRepo.getTodayRevenueByCompany(
                        company,
                        LocalDateTime.now()
                                .toLocalDate()
                                .atStartOfDay()
                );

        Long totalProducts =
                productRepo.countByCompany(company);

        Long totalCashiers =
                userRepo.countByCompanyAndRole(
                        company,
                        com.pos.pos_system.auth.entity.Role.CASHIER
                );

        res.setTotalRevenue(
                totalRevenue != null ? totalRevenue : 0.0
        );

        res.setTotalBills(
                totalBills != null ? totalBills : 0
        );

        res.setTodayRevenue(
                todayRevenue != null ? todayRevenue : 0.0
        );

        res.setTotalProducts(totalProducts);
        res.setTotalCashiers(totalCashiers);

        res.setLowStockProducts(
                getLowStockProducts(company)
        );

        return res;
    }

    // 🧾 CASHIER DASHBOARD
    public CashierDashboardResponse getCashierDashboard(
            User cashier
    ) {

        CashierDashboardResponse res =
                new CashierDashboardResponse();

        Double totalRevenue =
                billRepo.getCashierRevenue(cashier);

        Long totalBills =
                billRepo.getCashierBills(cashier);

        res.setCashierName(cashier.getName());

        res.setSalesToday(
                totalRevenue != null ? totalRevenue : 0.0
        );

        res.setBillsCreatedToday(
                totalBills != null ? totalBills : 0
        );

        return res;
    }

    // 📦 LOW STOCK PRODUCTS
    private List<LowStockResponse> getLowStockProducts(
            Company company
    ) {

        return productRepo
                .findByCompanyAndQuantityLessThan(
                        company,
                        5
                )
                .stream()
                .map(product -> {

                    LowStockResponse response =
                            new LowStockResponse();

                    response.setProductId(
                            product.getId()
                    );

                    response.setName(
                            product.getName()
                    );

                    response.setQuantity(
                            product.getQuantity()
                    );

                    return response;
                })
                .toList();
    }
}