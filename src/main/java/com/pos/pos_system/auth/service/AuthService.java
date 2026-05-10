package com.pos.pos_system.auth.service;

import com.pos.pos_system.auth.dto.CreateUserRequest;
import com.pos.pos_system.auth.entity.Role;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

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
        cashier.setCreatedBy(admin);

        return userRepository.save(cashier);
    }
}