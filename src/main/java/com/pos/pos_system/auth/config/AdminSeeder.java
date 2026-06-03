package com.pos.pos_system.auth.config;

import com.pos.pos_system.auth.entity.Role;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import com.pos.pos_system.company.entity.Company;
import com.pos.pos_system.company.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // 1. CREATE DEFAULT COMPANY
        Company company;

        if (companyRepository.count() == 0) {

            company = new Company();
            company.setCompanyId("CMP-ROOT");
            company.setCompanyName("ROOT COMPANY");
            company.setCompanyAddress("SYSTEM GENERATED");
            company.setDescription("Default system company");
            company.setContactNumbers(List.of("0000000000"));
            company.setEmail("root@pos.com");
            company.setLicenseDueDate(LocalDate.now().plusYears(100));
            company.setCreatedDate(LocalDateTime.now());

            company = companyRepository.save(company);

            System.out.println("Default company created");
        } else {
            company = companyRepository.findAll().get(0);
        }

        // 2. SUPER ADMIN
        String superAdminEmail = "super@pos.com";

        if (userRepository.findByEmail(superAdminEmail).isEmpty()) {

            User superAdmin = new User();
            superAdmin.setName("Super Admin");
            superAdmin.setEmail(superAdminEmail);
            superAdmin.setPassword(passwordEncoder.encode("super123"));
            superAdmin.setRole(Role.SUPER_ADMIN);
            superAdmin.setCompany(company);

            userRepository.save(superAdmin);

            System.out.println("Super admin created");
        }

        // 3. DEFAULT ADMIN
        String adminEmail = "admin@pos.com";

        if (userRepository.findByEmail(adminEmail).isEmpty()) {

            User admin = new User();
            admin.setName("Shop Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setCompany(company);

            userRepository.save(admin);

            System.out.println("Default admin created");
        }
    }
}