package com.example.healthcaresystem.Admin;

import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Doctor.DoctorRepository;
import com.example.healthcaresystem.Doctor.Speciality;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRepository;
import com.example.healthcaresystem.Roles.Role;
import com.example.healthcaresystem.User.User;
import com.example.healthcaresystem.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // ------------------ Admin ------------------
        boolean adminExists = userRepository.existsByRole(Role.ADMIN);
        if (!adminExists) {
            Admin admin = new Admin("ruaa", "Admin");
            adminRepository.save(admin);

            User adminUser = User.builder()
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .roleId(admin.getId())
                    .build();
            userRepository.save(adminUser);

            System.out.println("First admin created: admin@example.com / admin123");
        }

    }
}
