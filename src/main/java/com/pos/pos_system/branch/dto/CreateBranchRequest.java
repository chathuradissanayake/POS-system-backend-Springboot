package com.pos.pos_system.branch.dto;

import lombok.Data;

@Data
public class CreateBranchRequest {

    private String branchName;
    private String address;
    private String contactNumber;
}