package com.pos.pos_system.auth.controller;

import com.pos.pos_system.auth.dto.*;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.auth.service.AuthService;
import com.pos.pos_system.auth.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/auth/admin")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final AuthUtil authUtil;


    @PostMapping("/create-cashier")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public User createCashier(
            @RequestBody CreateUserRequest request,
            Authentication authentication
    ) {

        User creator = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return authService.createCashier(request, creator);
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

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create-branch-manager")
    public User createBranchManager(
            @RequestBody CreateBranchManagerRequest request,
            Authentication authentication
    ) {

        User admin = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow();

        return authService.createBranchManager(
                request,
                admin
        );
    }

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }
}

