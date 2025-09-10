package com.example.healthcaresystem.Admin;

import com.example.healthcaresystem.Doctor.*;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRegistrationRequest;
import com.example.healthcaresystem.Patient.PatientUpdateRequest;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Data
@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // DOCTOR ENDPOINTS

    @GetMapping("/doctors")
    public ResponseEntity<?> getAllDoctors() {
        try {
            List<Doctor> doctors = this.adminService.getDoctors();
            return ResponseEntity.ok(doctors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/doctors/{doctorId}")
    public ResponseEntity<?> getDoctorById(@PathVariable Long doctorId) {
        try {
            Doctor doctor = this.adminService.getDoctorById(doctorId);
            return ResponseEntity.ok(doctor);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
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
            return ResponseEntity.status(HttpStatus.CREATED).body(doctor);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while creating the doctor");
        }
    }

    @PutMapping("/doctors/{doctorId}")
    public ResponseEntity<?> updateDoctor(@PathVariable Long doctorId,
                                          @RequestBody DoctorUpdateRequest request) {
        try {
            Doctor updatedDoctor = this.adminService.updateDoctor(
                    doctorId,
                    request.getFirstName(),
                    request.getLastName(),
                    request.getSpeciality()
            );
            return ResponseEntity.ok(updatedDoctor);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("An error occurred while updating the doctor");
        }
    }

    @DeleteMapping("/doctors/{doctorId}")
    public ResponseEntity<?> deleteDoctor(@PathVariable Long doctorId) {
        try {
            this.adminService.deleteDoctor(doctorId);
            return ResponseEntity.ok(Map.of("message", "Doctor deleted successfully"));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("An error occurred while deleting the doctor");
        }
    }

    // PATIENT ENDPOINTS

    @GetMapping("/patients")
    public ResponseEntity<?> getAllPatients() {
        try {
            List<Patient> patients = this.adminService.getPatients();
            return ResponseEntity.ok(patients);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/patients/{patientId}")
    public ResponseEntity<?> getPatientById(@PathVariable Long patientId) {
        try {
            Patient patient = this.adminService.getPatientById(patientId);
            return ResponseEntity.ok(patient);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/register-patient")
    public ResponseEntity<?> registerPatient(@RequestBody PatientRegistrationRequest request) {
        try {
            Patient patient = this.adminService.createPatient(
                    request.getFirstName(),
                    request.getLastName(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getDateOfBirth(),
                    request.getPhoneNumber()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(patient);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while creating the patient");
        }
    }

    @PutMapping("/patients/{patientId}")
    public ResponseEntity<?> updatePatient(@PathVariable Long patientId,
                                           @RequestBody PatientUpdateRequest request) {
        try {
            Patient updatedPatient = this.adminService.updatePatient(
                    patientId,
                    request.getFirstName(),
                    request.getLastName(),
                    request.getDateOfBirth(),
                    request.getPhoneNumber()
            );
            return ResponseEntity.ok(updatedPatient);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while updating the patient");
        }
    }

    @DeleteMapping("/patients/{patientId}")
    public ResponseEntity<?> deletePatient(@PathVariable Long patientId) {
        try {
            this.adminService.deletePatient(patientId);
            return ResponseEntity.ok(Map.of("message", "Patient deleted successfully"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while deleting the patient");
        }
    }



    // Add doctor availability

    @PostMapping("/doctors/{doctorId}/availability")
    public ResponseEntity<?> addDoctorAvailability(
            @PathVariable Long doctorId,
            @RequestBody DoctorAvailabilityRequest request) {

        try {
            Doctor doctor = adminService.addDoctorAvailability(
                    doctorId,
                    request.getDays(),           // List<WeekDays> e.g., SUNDAY-THURSDAY
                    request.getStartTime(),      // 09:00
                    request.getEndTime(),        // 17:00
                    request.getIntervalMinutes() // 30
            );
            return ResponseEntity.ok(doctor);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }


}