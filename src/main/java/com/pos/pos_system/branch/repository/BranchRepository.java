package com.pos.pos_system.branch.repository;

import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.company.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    List<Branch> findByCompany(Company company);

    Optional<Branch> findByBranchCodeAndCompany(
            String branchCode,
            Company company
    );
}