package com.pos.pos_system.billing.repository;

import com.pos.pos_system.billing.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillRepository extends JpaRepository<Bill, Long> {
}
