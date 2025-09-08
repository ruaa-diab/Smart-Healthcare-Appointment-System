package com.example.healthcaresystem.Admin;

import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Doctor.DoctorRegistrationRequest;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRegistrationRequest;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Data
@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }




    @PostMapping("/register-doctor")
    public ResponseEntity<?> registerDoctor(@RequestBody DoctorRegistrationRequest request) {
        try {
            Doctor doctor = this.adminService.createDoctor(
                    request.getFirstName(),
                    request.getLastName(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getSpeciality()
            );
            return ResponseEntity.ok(doctor);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/register-patient")

    public ResponseEntity<?> registerPatient(@RequestBody PatientRegistrationRequest request) {
        System.out.println("=== REGISTER PATIENT METHOD CALLED ===");
        System.out.println("Request received for email: " + request.getEmail());

        try {
            Patient patient = this.adminService.createPatient(
                    request.getFirstName(),
                    request.getLastName(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getDateOfBirth(),
                    request.getPhoneNumber()
            );
            System.out.println("Patient created successfully: " + patient.getPatientId());
            return ResponseEntity.ok(patient);
        } catch (Exception e) {
            System.out.println("Error in registerPatient: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}



