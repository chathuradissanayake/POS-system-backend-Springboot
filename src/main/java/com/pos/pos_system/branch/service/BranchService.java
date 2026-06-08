package com.pos.pos_system.branch.service;

import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.branch.dto.CreateBranchRequest;
import com.pos.pos_system.branch.entity.Branch;
import com.pos.pos_system.branch.repository.BranchRepository;
import com.pos.pos_system.company.entity.Company;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BranchService {

    private final BranchRepository branchRepository;

    public BranchService(
            BranchRepository branchRepository
    ) {
        this.branchRepository = branchRepository;
    }

    private String generateBranchCode() {

        long count = branchRepository.count() + 1;

        return String.format("BR%03d", count);
    }

    public Branch createBranch(
            CreateBranchRequest request,
            User admin
    ) {

        Company company = admin.getCompany();

        Branch branch = new Branch();

        branch.setBranchCode(generateBranchCode());
        branch.setBranchName(request.getBranchName());
        branch.setAddress(request.getAddress());
        branch.setContactNumber(request.getContactNumber());

        branch.setCompany(company);

        return branchRepository.save(branch);
    }

    public List<Branch> getBranches(User admin) {

        return branchRepository.findByCompany(
                admin.getCompany()
        );
    }
}