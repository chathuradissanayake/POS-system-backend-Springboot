package com.pos.pos_system.company.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreateCompanyRequest {

    private String companyName;
    private String companyAddress;
    private String description;
    private List<String> contactNumbers;
    private String email;
    private LocalDate licenseDueDate;
}