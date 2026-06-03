package com.pos.pos_system.company.controller;

import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.auth.util.AuthUtil;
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
    private final UserRepository userRepository;
    private final AuthUtil authUtil;

    public CompanyController(CompanyService service,
                             UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
        this.authUtil = new AuthUtil(userRepository);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping
    public Company createCompany(
            @RequestBody CreateCompanyRequest request,
            Authentication authentication
    ) {

        String email = authentication.getName();

        User user = authUtil.getCurrentUser(authentication);

        if (user.getRole() != Role.SUPER_ADMIN) {
            throw new RuntimeException("Only SUPER_ADMIN can create company");
        }

        return service.createCompany(request);
    }
}