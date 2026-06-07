package com.pos.pos_system.auth.dto;

import lombok.Data;

@Data
public class CreateBranchManagerRequest {

    private String name;

    private String email;

    private String password;

    private Long branchId;
}