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

        // ------------------ Doctor ------------------
//        boolean doctorExists = doctorRepository.count() > 0;
//        if (doctorExists) {
//            Doctor doctor = new Doctor("John", "Doe", Speciality.CARDIOLOGY);
//            doctorRepository.save(doctor);
//
//            User doctorUser = User.builder()
//                    .email("doctor@example.com")
//                    .password(passwordEncoder.encode("doctor123"))
//                    .role(Role.DOCTOR)
//                    .roleId(doctor.getDoctorId())
//                    .build();
//            userRepository.save(doctorUser);
//
//            System.out.println("Default doctor created: doctor@example.com / doctor123");
//        }
//
//        // ------------------ Patient ------------------
//        boolean patientExists = patientRepository.count() > 0;
//        if (!patientExists) {
//            Patient patient = new Patient(
//                    "Alice",
//                    "Smith",
//                    LocalDate.of(1995, 8, 20),
//                    "1234567890"
//            );
//            patientRepository.save(patient);
//
//            User patientUser = User.builder()
//                    .email("patient@example.com")
//                    .password(passwordEncoder.encode("patient123"))
//                    .role(Role.PATIENT)
//                    .roleId(patient.getPatientId())
//                    .build();
//            userRepository.save(patientUser);
//
//            System.out.println("Default patient created: patient@example.com / patient123");
//        }
//    }
    }
}
