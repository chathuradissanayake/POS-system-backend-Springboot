package com.pos.pos_system.auth.controller;

import com.pos.pos_system.auth.dto.CreateAdminRequest;
import com.pos.pos_system.auth.dto.CreateUserRequest;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.auth.service.AuthService;
import com.pos.pos_system.auth.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.pos.pos_system.auth.dto.LoginRequest;
import com.pos.pos_system.auth.dto.LoginResponse;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/auth/admin")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final AuthUtil authUtil;


    @PostMapping("/create-cashier")
    public User createCashier(
            @RequestBody CreateUserRequest request,
            Authentication authentication
    ) {

        String email = authentication.getName();

        User admin = authUtil.getCurrentUser(authentication);

        return authService.createCashier(request, admin);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping("/create-admin")
    public User createAdmin(
            @RequestBody CreateAdminRequest request,
            Authentication authentication
    ) {

        String email = authentication.getName();

        User superAdmin = authUtil.getCurrentUser(authentication);

        return authService.createAdmin(request, superAdmin);
    }

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }
}

