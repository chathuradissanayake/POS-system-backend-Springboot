package com.pos.pos_system.billing.repository;

import com.pos.pos_system.billing.entity.Bill;
import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.company.entity.Company;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


public interface BillRepository extends JpaRepository<Bill, Long> {

    // TOTAL REVENUE (COMPANY LEVEL)
    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM Bill b
        WHERE b.company = :company
    """)
    double getTotalRevenueByCompany(@Param("company") Company company);

    // TOTAL REVENUE (BRANCH LEVEL)
    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM Bill b
        WHERE b.branch = :branch
    """)
    double getTotalRevenueByBranch(Branch branch);

    @Query("""
        SELECT COUNT(b)
        FROM Bill b
        WHERE b.branch = :branch
    """)
    Long getTotalBillsByBranch(Branch branch);

    @Query("""
        SELECT COALESCE(SUM(b.totalAmount),0)
        FROM Bill b
        WHERE b.branch = :branch
        AND b.createdAt >= :start
    """)
    Double getTodayRevenueByBranch(
            Branch branch,
            LocalDateTime start
    );

    // CASHIER REVENUE (UNCHANGED - still valid)
    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM Bill b
        WHERE b.cashier = :cashier
    """)
    double getCashierRevenue(@Param("cashier") User cashier);

    // TOTAL BILLS (COMPANY LEVEL)
    @Query("""
        SELECT COUNT(b)
        FROM Bill b
        WHERE b.company = :company
    """)
    long getTotalBillsByCompany(@Param("company") Company company);

    // TODAY REVENUE (COMPANY LEVEL)
    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM Bill b
        WHERE b.company = :company
        AND b.createdAt >= :start
    """)
    double getTodayRevenueByCompany(
            @Param("company") Company company,
            @Param("start") LocalDateTime start
    );


    // CASHIER BILLS (UNCHANGED - still valid)
    @Query("""
        SELECT COUNT(b)
        FROM Bill b
        WHERE b.cashier = :cashier
    """)
    long getCashierBills(@Param("cashier") User cashier);





    List<Bill> findByCompanyOrderByCreatedAtDesc(
            Company company
    );

    Optional<Bill> findByIdAndCompany(
            Long id,
            Company company
    );

    List<Bill> findByBranchOrderByCreatedAtDesc(
            Branch branch
    );

    Optional<Bill> findByInvoiceNumberAndCompany(
            String invoiceNumber,
            Company company
    );

    List<Bill> findByCompanyAndCreatedAtBetween(
            Company company,
            LocalDateTime start,
            LocalDateTime end
    );
}