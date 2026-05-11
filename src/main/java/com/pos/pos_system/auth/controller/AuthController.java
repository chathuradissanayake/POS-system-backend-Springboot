package com.pos.pos_system.auth.controller;

import com.pos.pos_system.auth.dto.CreateAdminRequest;
import com.pos.pos_system.auth.dto.CreateUserRequest;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.pos.pos_system.auth.dto.LoginRequest;
import com.pos.pos_system.auth.dto.LoginResponse;

@RestController
@RequestMapping("/auth/admin")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    @PostMapping("/create-cashier")
    public User createCashier(
            @RequestBody CreateUserRequest request
    ) {

        // TEMPORARY ADMIN FETCH
        User admin = userRepository
                .findByEmail("admin@pos.com")
                .orElseThrow(() ->
                        new RuntimeException("Admin not found")
                );

        return authService.createCashier(request, admin);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping("/create-admin")
    public User createAdmin(
            @RequestBody CreateAdminRequest request
    ) {

        User superAdmin = userRepository
                .findByEmail("super@pos.com")
                .orElseThrow(() ->
                        new RuntimeException("Super admin not found")
                );

        return authService.createAdmin(request, superAdmin);
    }

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }
}

//@PostMapping("/create-cashier")
//public User createCashier(
//        @RequestBody CreateUserRequest request,
//        Authentication authentication
//) {
//
//    String email = authentication.getName();
//
//    User admin = userRepository
//            .findByEmail(email)
//            .orElseThrow();
//
//    return authService.createCashier(request, admin);
//}
