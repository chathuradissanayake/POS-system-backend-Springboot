package com.pos.pos_system.billing.controller;

import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.billing.dto.BillRequest;
import com.pos.pos_system.billing.entity.Bill;
import com.pos.pos_system.billing.dto.response.BillResponse;
import com.pos.pos_system.billing.service.BillService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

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
    public BillResponse createBill(
            @RequestBody BillRequest request,
            Authentication authentication
    ) {

        User user = getLoggedInUser(authentication);

        Bill bill = billService.createBill(request, user);

        return billService.toResponse(bill);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER','CASHIER')")

    public List<BillResponse> getBills(
            Authentication authentication
    ) {

        return billService.getBills(
                getLoggedInUser(authentication)
        );
    }

    @GetMapping("/branch/{branchId}")
    @PreAuthorize("hasAnyRole('ADMIN','BRANCH_MANAGER')")

    public List<BillResponse> getBillsByBranch(
            @PathVariable Long branchId,
            Authentication authentication
    ) {

        return billService.getBillsByBranch(
                branchId,
                getLoggedInUser(authentication)
        );
    }


    @GetMapping("/{id}")
    @PreAuthorize(
            "hasAnyRole('ADMIN','BRANCH_MANAGER','CASHIER')"
    )
    public BillResponse getBill(
            @PathVariable Long id,
            Authentication authentication
    ) {

        return billService.getBillById(
                id,
                getLoggedInUser(authentication)
        );
    }


    @GetMapping("/invoice/{invoiceNumber}")
    @PreAuthorize(
            "hasAnyRole('ADMIN','BRANCH_MANAGER','CASHIER')"
    )
    public BillResponse getInvoice(
            @PathVariable String invoiceNumber,
            Authentication authentication
    ) {

        return billService.getBillByInvoice(
                invoiceNumber,
                getLoggedInUser(authentication)
        );
    }


    @GetMapping("/today")
    @PreAuthorize(
            "hasAnyRole('ADMIN','BRANCH_MANAGER','CASHIER')"
    )
    public List<BillResponse> getTodayBills(
            Authentication authentication
    ) {

        return billService.getTodayBills(
                getLoggedInUser(authentication)
        );
    }




}