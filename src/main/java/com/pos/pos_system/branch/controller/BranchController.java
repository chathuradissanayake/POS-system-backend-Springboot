package com.pos.pos_system.branch.controller;

import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.branch.dto.CreateBranchRequest;
import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.branch.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;
    private final UserRepository userRepository;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Branch createBranch(
            @RequestBody CreateBranchRequest request,
            Authentication authentication
    ) {

        User admin = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow();

        return branchService.createBranch(
                request,
                admin
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<Branch> getBranches(
            Authentication authentication
    ) {

        User admin = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow();

        return branchService.getBranches(admin);
    }
}