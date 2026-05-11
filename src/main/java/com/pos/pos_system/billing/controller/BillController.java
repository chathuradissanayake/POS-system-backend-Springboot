package com.pos.pos_system.billing.controller;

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

    public BillController(BillService service) {
        this.service = service;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
    @PostMapping
    public Bill createBill(@RequestBody BillRequest request, Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        return service.createBill(request, user);
    }
}