package com.pos.pos_system.billing.controller;

import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.billing.dto.BillRequest;
import com.pos.pos_system.billing.entity.Bill;
import com.pos.pos_system.billing.service.BillService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bills")
@CrossOrigin
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;
    private final UserRepository userRepository;

    private User getLoggedInUser(Authentication authentication) {

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER','CASHIER')")
    public Bill createBill(
            @RequestBody BillRequest request,
            Authentication authentication
    ) {

        return billService.createBill(
                request,
                getLoggedInUser(authentication)
        );
    }
}