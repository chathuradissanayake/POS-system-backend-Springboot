package com.pos.pos_system.auth.dto;

import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.company.dto.CompanyDto;
import com.pos.pos_system.branch.dto.BranchDto;
import lombok.*;

@Data
public class UserDto {

    private Long id;
    private String name;
    private String email;
    private String role;

    private CompanyDto company;
    private BranchDto branch;

    public UserDto(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.role = user.getRole().name();

        if (user.getCompany() != null) {
            this.company = new CompanyDto(user.getCompany());
        }

        if (user.getBranch() != null) {
            this.branch = new BranchDto(user.getBranch());
        }
    }
}