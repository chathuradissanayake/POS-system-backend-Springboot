package com.pos.pos_system.billing.repository;

import com.pos.pos_system.billing.entity.Bill;
import com.pos.pos_system.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;

public interface BillRepository extends JpaRepository<Bill, Long> {

    // TOTAL REVENUE FOR ADMIN
    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM Bill b
        WHERE b.cashier.createdBy = :admin
    """)
    double getTotalRevenueByAdmin(User admin);

    // TOTAL BILL COUNT
    @Query("""
        SELECT COUNT(b)
        FROM Bill b
        WHERE b.cashier.createdBy = :admin
    """)
    long getTotalBillsByAdmin(User admin);

    // TODAY REVENUE
    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM Bill b
        WHERE b.cashier.createdBy = :admin
        AND b.createdAt >= :start
    """)
    double getTodayRevenue(
            User admin,
            LocalDateTime start
    );

    // CASHIER REVENUE
    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM Bill b
        WHERE b.cashier = :cashier
    """)
    double getCashierRevenue(User cashier);

    // CASHIER BILL COUNT
    @Query("""
        SELECT COUNT(b)
        FROM Bill b
        WHERE b.cashier = :cashier
    """)
    long getCashierBills(User cashier);
}