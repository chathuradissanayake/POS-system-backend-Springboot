package com.pos.pos_system.auth.controller;

import com.pos.pos_system.auth.dto.CreateUserRequest;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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
}

//package com.pos.pos_system.auth.controller;
//
//import com.pos.pos_system.auth.dto.CreateUserRequest;
//import com.pos.pos_system.auth.entity.User;
//import com.pos.pos_system.auth.service.AuthService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/auth/admin")
//@RequiredArgsConstructor
//public class AuthController {
//
//    private final AuthService authService;
//
//    @PostMapping("/create-cashier")
//    public User createCashier(
//            @RequestBody CreateUserRequest request,
//            @RequestAttribute User admin   // will be replaced by JWT later
//    ) {
//        return authService.createCashier(request, admin);
//    }
//}