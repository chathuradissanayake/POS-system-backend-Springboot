package com.pos.pos_system.company.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyId;

    private String companyName;

    private String companyAddress;

    private String description;

    @ElementCollection
    private List<String> contactNumbers;

    private String email;

    private LocalDate licenseDueDate;

    private LocalDateTime createdDate;
}