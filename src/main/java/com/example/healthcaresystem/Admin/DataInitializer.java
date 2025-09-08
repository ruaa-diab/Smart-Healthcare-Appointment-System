package com.example.healthcaresystem.Admin;

import com.example.healthcaresystem.Roles.Role;
import com.example.healthcaresystem.User.User;
import com.example.healthcaresystem.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Check if an admin already exists
        boolean adminExists = userRepository.existsByRole(Role.ADMIN);

        if (!adminExists) {
            // Create the first admin
            User admin = User.builder()
                    .firstName("ruaa")
                    .lastName("Admin")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("admin123")) // default password
                    .role(Role.ADMIN)
                    .roleId(null) // optional: if you have an Admin entity, link here
                    .build();

            userRepository.save(admin);
            System.out.println("First admin created: admin@example.com / admin123");
        }
    }
}
