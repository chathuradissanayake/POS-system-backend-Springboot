package com.pos.pos_system.billing.repository;

import com.pos.pos_system.billing.entity.BillItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillItemRepository extends JpaRepository<BillItem, Long> {
    boolean existsByProductId(Long productId);
}