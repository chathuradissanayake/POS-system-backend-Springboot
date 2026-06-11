package com.pos.pos_system.auth.repository;

import com.pos.pos_system.auth.entity.Role;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.company.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    List<User> findByCompanyId(Long companyId);
    Long countByCompanyAndRole(Company company, Role role);
    Long countByBranchAndRole(
            Branch branch,
            Role role
    );
}