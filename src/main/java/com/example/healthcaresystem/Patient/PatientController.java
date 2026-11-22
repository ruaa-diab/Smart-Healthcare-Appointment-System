package com.example.healthcaresystem.Patient;

import com.example.healthcaresystem.Appointment.SlotAlreadyTakenException;

import com.example.healthcaresystem.Appointment.Appointment;
import com.example.healthcaresystem.Appointment.AppointmentBookingRequest;
import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Doctor.Speciality;
import com.example.healthcaresystem.MedicalRecord.MedicalRecord;
import com.example.healthcaresystem.Prescription.Prescription;
import com.example.healthcaresystem.User.User;
import com.example.healthcaresystem.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final UserRepository userRepository;

    // Helper method to extract patient ID from authentication
    // Fixed helper method to extract patient ID from authentication
    private Long getAuthenticatedPatientId(Authentication authentication) {
        String email = authentication.getName(); // This is the email from JWT

        // Look up the user by email to get their role_id (which should be patient_id)
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));

        // Verify this is actually a patient
        if (!user.getRole().toString().equalsIgnoreCase("PATIENT")) {
            throw new IllegalStateException("User is not a patient: " + email);
        }

        return user.getRoleId(); // This should be the patient_id
    }
    // Get patient profile - Only their own
    @GetMapping("/profile")
    public ResponseEntity<?> getPatientProfile(Authentication authentication) {
        try {
            Long authenticatedPatientId = getAuthenticatedPatientId(authentication);
            Patient patient = patientService.getPatientById(authenticatedPatientId, authenticatedPatientId);
            return ResponseEntity.ok(patient);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Update patient profile - Only their own
    @PutMapping("/profile")
    public ResponseEntity<?> updatePatientProfile(
            @RequestBody PatientUpdateRequest request,
            Authentication authentication) {
        try {
            Long authenticatedPatientId = getAuthenticatedPatientId(authentication);
            Patient updatedPatient = patientService.updatePatientProfile(
                    authenticatedPatientId,
                    request.getFirstName(),
                    request.getLastName(),
                    request.getDateOfBirth(),
                    request.getPhoneNumber(),
                    authenticatedPatientId
            );
            return ResponseEntity.ok(updatedPatient);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get patient's medical record - Only their own
    @GetMapping("/medical-record")
    public ResponseEntity<?> getPatientMedicalRecord(Authentication authentication) {
        try {
            Long authenticatedPatientId = getAuthenticatedPatientId(authentication);
            MedicalRecord record = patientService.getPatientMedicalRecord(authenticatedPatientId, authenticatedPatientId);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get patient's prescriptions - Only their own
    @GetMapping("/prescriptions")
    public ResponseEntity<?> getPatientPrescriptions(Authentication authentication) {
        try {
            Long authenticatedPatientId = getAuthenticatedPatientId(authentication);
            List<Prescription> prescriptions = patientService.getPatientPrescriptions(authenticatedPatientId, authenticatedPatientId);
            return ResponseEntity.ok(prescriptions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get patient's active prescriptions - Only their own
    @GetMapping("/prescriptions/active")
    @PreAuthorize("hasAuthority('prescription:read')")
    public ResponseEntity<?> getPatientActivePrescriptions(Authentication authentication) {
        try {
            Long authenticatedPatientId = getAuthenticatedPatientId(authentication);
            List<Prescription> prescriptions = patientService.getPatientActivePrescriptions(authenticatedPatientId, authenticatedPatientId);
            return ResponseEntity.ok(prescriptions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Search doctors by specialty (no authentication required for viewing doctors)
    @GetMapping("/doctors/search")
    public ResponseEntity<?> searchDoctorsBySpecialty(@RequestParam Speciality specialty) {
        try {
            List<Doctor> doctors = patientService.searchDoctorsBySpecialty(specialty);
            return ResponseEntity.ok(doctors);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all doctors (no authentication required for viewing doctors)
    @GetMapping("/doctors")
    public ResponseEntity<?> getAllDoctors() {
        try {
            List<Doctor> doctors = patientService.getAllDoctors();
            return ResponseEntity.ok(doctors);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get doctor by ID (no authentication required for viewing doctor info)
    @GetMapping("/doctors/{doctorId}")
    public ResponseEntity<?> getDoctorById(@PathVariable Long doctorId) {
        try {
            Doctor doctor = patientService.getDoctorById(doctorId);
            return ResponseEntity.ok(doctor);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //  Get available slots or check a specific slot
    @GetMapping("/doctors/{doctorId}/slots")
    public ResponseEntity<?> getSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time) {

        if (time != null) {
            // Check specific time slot availability
            boolean isAvailable = patientService.isSlotAvailable(doctorId, date, time);
            return ResponseEntity.ok(Map.of("time", time, "available", isAvailable));
        } else {
            // Return all available slots for the day
            return ResponseEntity.ok(patientService.getAvailableSlots(doctorId, date));
        }
    }

    // Book appointment - Only for authenticated patient
    @PostMapping("/doctors/{doctorId}/book")
    public ResponseEntity<?> bookAppointment(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time,
            Authentication authentication) {
        try {
            Long authenticatedPatientId = getAuthenticatedPatientId(authentication);
            Appointment appointment = patientService.bookAppointment(doctorId, authenticatedPatientId, date, time);

            return ResponseEntity.ok("an appointment with the id "+appointment.getId()+" was created for you at "+time);
        } catch (SlotAlreadyTakenException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //  Cancel appointment - Only authenticated patient's own appointments
    @DeleteMapping("/appointments/{appointmentId}/cancel")
    public ResponseEntity<?> cancelAppointment(
            @PathVariable Long appointmentId,
            Authentication authentication) {
        try {
            Long authenticatedPatientId = getAuthenticatedPatientId(authentication);
            patientService.cancelAppointment(appointmentId, authenticatedPatientId);

            // Return cancellation confirmation with IDs
            Map<String, Object> response = Map.of(
                    "appointmentId", appointmentId,
                    "patientId", authenticatedPatientId,
                    "message", "Appointment cancelled successfully"
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }





    @GetMapping("/appointments/see")
    public ResponseEntity<?> getPatientUpcomingAppointments(Authentication authentication) {
        try {
            Long authenticatedPatientId = getAuthenticatedPatientId(authentication);
            List<Appointment> appointments = patientService.getPatientAppointments(authenticatedPatientId, authenticatedPatientId);

            List<Map<String, Object>> cleanAppointments = new ArrayList<>();
            for (Appointment apt : appointments) {
                Map<String, Object> appointmentData = new HashMap<>();
                appointmentData.put("appointmentId", apt.getId());
                appointmentData.put("date", apt.getAppointmentDate());
                appointmentData.put("time", apt.getAppointmentTime());
                appointmentData.put("doctorName", apt.getDoctor().getFirstName() + " " + apt.getDoctor().getLastName());
                cleanAppointments.add(appointmentData);
            }
            return ResponseEntity.ok(cleanAppointments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get specific appointment - Only their own
    @GetMapping("/appointments/{appointmentId}")
    public ResponseEntity<?> getAppointmentById(
            @PathVariable Long appointmentId,
            Authentication authentication) {
        try {
            Long authenticatedPatientId = getAuthenticatedPatientId(authentication);
            Appointment apt = patientService.getAppointmentById(appointmentId, authenticatedPatientId, authenticatedPatientId);
            List<Map<String, Object>> cleanAppointments = new ArrayList<>();

                Map<String, Object> appointmentData = new HashMap<>();
                appointmentData.put("appointmentId", apt.getId());
                appointmentData.put("date", apt.getAppointmentDate());
                appointmentData.put("time", apt.getAppointmentTime());
                appointmentData.put("doctorName", apt.getDoctor().getFirstName() + " " + apt.getDoctor().getLastName());
                cleanAppointments.add(appointmentData);

            return ResponseEntity.ok(cleanAppointments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }










}