package com.pos.pos_system.auth.service;

import com.pos.pos_system.auth.dto.*;
import com.pos.pos_system.auth.entity.Role;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.branch.repository.BranchRepository;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.company.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final BranchRepository branchRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public User createCashier(CreateUserRequest request, User creator) {

        // Only ADMIN or BRANCH_MANAGER can create cashier
        if (creator.getRole() != Role.ADMIN &&
                creator.getRole() != Role.BRANCH_MANAGER) {

            throw new RuntimeException(
                    "Only ADMIN or BRANCH_MANAGER can create cashier"
            );
        }

        User cashier = new User();
        cashier.setName(request.getName());
        cashier.setEmail(request.getEmail());
        cashier.setPassword(passwordEncoder.encode(request.getPassword()));
        cashier.setRole(Role.CASHIER);

        cashier.setCompany(creator.getCompany());
        Branch branch;

        if (creator.getRole() == Role.BRANCH_MANAGER) {

            // BRANCH_MANAGER can ONLY assign their own branch
            branch = creator.getBranch();

            if (branch == null) {
                throw new RuntimeException(
                        "Branch manager is not assigned to a branch"
                );
            }

        } else {

            if (request.getBranchId() == null) {
                throw new RuntimeException(
                        "Branch is required for cashier creation"
                );
            }

            // ADMIN selects branch from request
            branch = branchRepository.findById(
                    request.getBranchId()
            ).orElseThrow(
                    () -> new RuntimeException("Branch not found")
            );

            // security check (important)
            if (!branch.getCompany().getId()
                    .equals(creator.getCompany().getId())) {

                throw new RuntimeException(
                        "Branch does not belong to your company"
                );
            }
        }

        cashier.setBranch(branch);

        cashier.setCreatedBy(creator);

        return userRepository.save(cashier);
    }

    public User createAdmin(CreateAdminRequest request, User superAdmin) {

        if (superAdmin.getRole() != Role.SUPER_ADMIN) {
            throw new RuntimeException("Only SUPER_ADMIN can create admin");
        }
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new RuntimeException("Company not found"));

        User admin = new User();
        admin.setName(request.getName());
        admin.setEmail(request.getEmail());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setRole(Role.ADMIN);

        admin.setCompany(company);
        admin.setCreatedBy(superAdmin);

        return userRepository.save(admin);
    }

    public User createBranchManager(
            CreateBranchManagerRequest request,
            User admin
    ) {

        Branch branch = branchRepository.findById(
                request.getBranchId()
        ).orElseThrow(() ->
                new RuntimeException("Branch not found")
        );

        if (!branch.getCompany().getId()
                .equals(admin.getCompany().getId())) {

            throw new RuntimeException(
                    "Branch does not belong to your company"
            );
        }

        User manager = new User();

        manager.setName(request.getName());
        manager.setEmail(request.getEmail());

        manager.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        manager.setRole(Role.BRANCH_MANAGER);

        manager.setCompany(admin.getCompany());

        manager.setBranch(branch);

        manager.setCreatedBy(admin);

        return userRepository.save(manager);
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Invalid email")
                );

        boolean matches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!matches) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtService.generateToken(user);

        return new LoginResponse(
                token,
                user.getRole().name()
        );
    }


}