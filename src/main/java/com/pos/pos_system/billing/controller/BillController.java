package com.pos.pos_system.billing.controller;

import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.billing.dto.BillRequest;
import com.pos.pos_system.billing.entity.Bill;
import com.pos.pos_system.billing.service.BillService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.security.core.Authentication;
import com.pos.pos_system.auth.entity.User;

@RestController
@RequestMapping("/bills")
@CrossOrigin
public class BillController {

    private final BillService service;
    private final UserRepository userRepository;

    public BillController(BillService service,
                          UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    public Bill createBill(@RequestBody BillRequest request,
                           Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return service.createBill(request, user);
    }
}