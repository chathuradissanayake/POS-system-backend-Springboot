package com.pos.pos_system.auth.service;

import com.pos.pos_system.auth.dto.CreateAdminRequest;
import com.pos.pos_system.auth.dto.CreateUserRequest;
import com.pos.pos_system.auth.entity.Role;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.company.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.pos.pos_system.auth.dto.LoginRequest;
import com.pos.pos_system.auth.dto.LoginResponse;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public User createCashier(CreateUserRequest request, User admin) {

        // only ADMIN can create cashier
        if (admin.getRole() != Role.ADMIN) {
            throw new RuntimeException("Only ADMIN can create cashier");
        }

        User cashier = new User();
        cashier.setName(request.getName());
        cashier.setEmail(request.getEmail());
        cashier.setPassword(passwordEncoder.encode(request.getPassword()));
        cashier.setRole(Role.CASHIER);

        // link cashier to admin
        cashier.setCompany(admin.getCompany());
        cashier.setCreatedBy(admin);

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