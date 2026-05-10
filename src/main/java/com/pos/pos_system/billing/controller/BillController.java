package com.pos.pos_system.billing.controller;

import com.pos.pos_system.billing.dto.BillRequest;
import com.pos.pos_system.billing.entity.Bill;
import com.pos.pos_system.billing.service.BillService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bills")
@CrossOrigin
public class BillController {

    private final BillService service;

    public BillController(BillService service) {
        this.service = service;
    }

    @PostMapping
    public Bill createBill(@RequestBody BillRequest request) {
        return service.createBill(request);
    }
}