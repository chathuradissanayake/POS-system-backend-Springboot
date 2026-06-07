package com.pos.pos_system.branch.entity;

import com.pos.pos_system.company.entity.Company;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "branches")
@Data
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String branchCode;

    private String branchName;

    private String address;

    private String contactNumber;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;
}