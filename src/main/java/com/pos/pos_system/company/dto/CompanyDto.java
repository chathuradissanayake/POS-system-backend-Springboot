package com.pos.pos_system.company.dto;

import com.pos.pos_system.company.entity.Company;
import lombok.*;

@Data
public class CompanyDto {

    private Long id;
    private String companyId;
    private String companyName;

    public CompanyDto(Company company) {
        this.id = company.getId();
        this.companyId = company.getCompanyId();
        this.companyName = company.getCompanyName();
    }
}