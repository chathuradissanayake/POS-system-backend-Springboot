package com.pos.pos_system.company.service;

import com.pos.pos_system.company.dto.CreateCompanyRequest;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.company.repository.CompanyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class CompanyService {

    private final CompanyRepository repo;

    public CompanyService(CompanyRepository repo) {
        this.repo = repo;
    }

    public Company createCompany(CreateCompanyRequest request) {

        Company company = new Company();

        company.setCompanyId("CMP-" + UUID.randomUUID().toString().substring(0, 8));
        company.setCompanyName(request.getCompanyName());
        company.setCompanyAddress(request.getCompanyAddress());
        company.setDescription(request.getDescription());
        company.setContactNumbers(request.getContactNumbers());
        company.setEmail(request.getEmail());
        company.setLicenseDueDate(request.getLicenseDueDate());
        company.setCreatedDate(LocalDateTime.now());

        return repo.save(company);
    }
}