package com.pos.pos_system.branch.dto;

import com.pos.pos_system.branch.entity.Branch;
import lombok.Data;

@Data
public class BranchDto {

    private Long id;
    private String branchCode;
    private String branchName;

    public BranchDto(Branch branch) {
        this.id = branch.getId();
        this.branchCode = branch.getBranchCode();
        this.branchName = branch.getBranchName();
    }
}