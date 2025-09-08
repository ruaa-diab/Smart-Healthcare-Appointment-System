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
    private final AdminRepository adminRepository ;




    @Override
    public void run(String... args) throws Exception {
        boolean adminExists = userRepository.existsByRole(Role.ADMIN);

        if (!adminExists) {

            Admin admin = new Admin("ruaa", "Admin");
            adminRepository.save(admin);

            User user = User.builder()
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .roleId(admin.getId()) // link User to Admin entity
                    .build();

            userRepository.save(user);

            System.out.println("First admin created: admin@example.com / admin123");
        }
    }

}
