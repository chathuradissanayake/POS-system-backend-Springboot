package com.pos.pos_system.company.controller;

import com.pos.pos_system.company.dto.CreateCompanyRequest;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.company.service.CompanyService;
import com.pos.pos_system.auth.entity.Role;
import com.pos.pos_system.auth.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/companies")
public class CompanyController {

    private final CompanyService service;

    public CompanyController(CompanyService service) {
        this.service = service;
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping
    public Company createCompany(
            @RequestBody CreateCompanyRequest request,
            Authentication authentication
    ) {

        User user = (User) authentication.getPrincipal();

        if (user.getRole() != Role.SUPER_ADMIN) {
            throw new RuntimeException("Only SUPER_ADMIN can create company");
        }

        return service.createCompany(request);
    }
}