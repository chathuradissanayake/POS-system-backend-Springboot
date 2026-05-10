package com.pos.pos_system.auth.config;

import com.pos.pos_system.auth.entity.Role;
import com.pos.pos_system.auth.entity.User;
import com.pos.pos_system.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // SUPER ADMIN
        String superAdminEmail = "super@pos.com";

        if (userRepository.findByEmail(superAdminEmail).isEmpty()) {

            User superAdmin = new User();
            superAdmin.setName("Super Admin");
            superAdmin.setEmail(superAdminEmail);
            superAdmin.setPassword(passwordEncoder.encode("super123"));
            superAdmin.setRole(Role.SUPER_ADMIN);

            userRepository.save(superAdmin);

            System.out.println("Super admin created");
        }

        // DEFAULT ADMIN
        String adminEmail = "admin@pos.com";

        if (userRepository.findByEmail(adminEmail).isEmpty()) {

            User admin = new User();
            admin.setName("Shop Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);

            userRepository.save(admin);

            System.out.println("Default admin created");
        }
    }
}