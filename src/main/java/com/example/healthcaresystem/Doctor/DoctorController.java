package com.example.healthcaresystem.Doctor;

import com.example.healthcaresystem.Appointment.Appointment;
import com.example.healthcaresystem.MedicalRecord.LabResultRequest;
import com.example.healthcaresystem.MedicalRecord.MedicalNoteRequest;
import com.example.healthcaresystem.MedicalRecord.MedicalRecord;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Prescription.Prescription;
import com.example.healthcaresystem.Prescription.PrescriptionRequest;
import com.example.healthcaresystem.Prescription.PrescriptionUpdateRequest;
import com.example.healthcaresystem.User.User;
import com.example.healthcaresystem.User.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;
    private final UserRepository userRepository;

    // Get doctor profile - only allow viewing own profile
    @GetMapping("/profile")
    public ResponseEntity<?> getDoctorProfile(Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);
            Doctor doctor = doctorService.getDoctorById(authenticatedDoctorId);
            return ResponseEntity.ok(doctor);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all patients (for doctor to view)
    @GetMapping("/patients")
    public ResponseEntity<?> getAllPatients() {
        try {
            List<Patient> patients = doctorService.getAllPatients();
            return ResponseEntity.ok(patients);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get specific patient
    @GetMapping("/patients/{patientId}")
    public ResponseEntity<?> getPatientById(@PathVariable Long patientId) {
        try {
            Patient patient = doctorService.getPatientById(patientId);
            return ResponseEntity.ok(patient);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get patient's medical record
    @GetMapping("/patients/{patientId}/medical-record")
    public ResponseEntity<?> getPatientMedicalRecord(@PathVariable Long patientId) {
        try {
            MedicalRecord record = doctorService.getPatientMedicalRecord(patientId);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Add medical note - using authenticated doctor's ID
    @PostMapping("/patients/{patientId}/notes")
    public ResponseEntity<?> addMedicalNote(
            @PathVariable Long patientId,
            @RequestBody MedicalNoteRequest request,
            Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);
            MedicalRecord record = doctorService.addMedicalNote(
                    patientId,
                    authenticatedDoctorId, // Use authenticated doctor's ID instead of request.getDoctorId()
                    request.getNoteContent()
            );
            return ResponseEntity.ok(record); // Return updated medical record
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Add lab result - using authenticated doctor's ID
    @PostMapping("/patients/{patientId}/lab-results")
    public ResponseEntity<?> addLabResult(
            @PathVariable Long patientId,
            @RequestBody LabResultRequest request,
            Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);
            MedicalRecord record = doctorService.addLabResult(
                    patientId,
                    authenticatedDoctorId, // Pass authenticated doctor's ID
                    request.getTestType(),
                    request.getResult()
            );
            return ResponseEntity.ok(record); // Return updated medical record
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Create prescription - using authenticated doctor's ID
    @PostMapping("/patients/{patientId}/prescriptions")
    public ResponseEntity<?> createPrescription(
            @PathVariable Long patientId,
            @RequestBody PrescriptionRequest request,
            Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);
            Prescription prescription = doctorService.createPrescription(
                    patientId,
                    authenticatedDoctorId, // Use authenticated doctor's ID instead of request.getDoctorId()
                    request.getMedications()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(prescription);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Get prescriptions by authenticated doctor - no need for doctorId in path
    @GetMapping("/prescriptions/my")
    public ResponseEntity<?> getMyPrescriptions(Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);
            List<Prescription> prescriptions = doctorService.getPrescriptionsByDoctor(authenticatedDoctorId);
            return ResponseEntity.ok(prescriptions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/patients/{patientId}/prescriptions")
    public ResponseEntity<?> getPatientPrescriptions(
            @PathVariable Long patientId,
            Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);
            // Optional: Add authorization check to ensure doctor can access this patient's prescriptions
            List<Prescription> prescriptions = doctorService.getPrescriptionsByPatient(patientId);
            return ResponseEntity.ok(prescriptions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // UPDATED: Update prescription - Add authentication and authorization
    @PutMapping("/prescriptions/{prescriptionId}")
    public ResponseEntity<?> updatePrescription(
            @PathVariable String prescriptionId,
            @RequestBody PrescriptionUpdateRequest request,
            Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);

            Prescription prescription = doctorService.updatePrescription(
                    prescriptionId,
                    request.getMedications(),
                    authenticatedDoctorId  // Pass the authenticated doctor ID for authorization
            );
            return ResponseEntity.ok(prescription);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // UPDATED: Mark prescription as completed - Add authentication and authorization
    @PutMapping("/prescriptions/{prescriptionId}/complete")
    public ResponseEntity<?> completePrescription(
            @PathVariable String prescriptionId,
            Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);

            Prescription prescription = doctorService.completePrescription(prescriptionId, authenticatedDoctorId);
            return ResponseEntity.ok(prescription);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // UPDATED: Cancel prescription - Add authentication and authorization
    @PutMapping("/prescriptions/{prescriptionId}/cancel")
    public ResponseEntity<?> cancelPrescription(
            @PathVariable String prescriptionId,
            Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);

            Prescription prescription = doctorService.cancelPrescription(prescriptionId, authenticatedDoctorId);
            return ResponseEntity.ok(prescription);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // UPDATED: Get prescription by ID - Add authentication and authorization
    @GetMapping("/prescriptions/{prescriptionId}")
    public ResponseEntity<?> getPrescription(
            @PathVariable String prescriptionId,
            Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);

            Prescription prescription = doctorService.getPrescriptionById(prescriptionId, authenticatedDoctorId);
            return ResponseEntity.ok(prescription);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Helper method to extract doctor ID from authentication
    private Long getAuthenticatedDoctorId(Authentication authentication) {
        String email = authentication.getName(); // This is the email from JWT

        // Look up the user by email to get their role_id (which should be doctor_id)
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));

        // Verify this is actually a doctor
        if (!user.getRole().toString().equalsIgnoreCase("DOCTOR")) {
            throw new IllegalStateException("User is not a doctor: " + email);
        }

        return user.getRoleId(); // This should be the doctor_id
    }

    // Get doctor's appointments - Only their own
    @GetMapping("/appointments/see")
    public ResponseEntity<?> getDoctorAppointments(Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);
            List<Appointment> appointments = doctorService.getDoctorAppointments(authenticatedDoctorId, authenticatedDoctorId);

            List<Map<String, Object>> cleanAppointments = new ArrayList<>();
            for (Appointment apt : appointments) {
                Map<String, Object> appointmentData = new HashMap<>();
                appointmentData.put("appointmentId", apt.getId());
                appointmentData.put("date", apt.getAppointmentDate());
                appointmentData.put("time", apt.getAppointmentTime());
                appointmentData.put("patientName", apt.getPatient().getFirstName() + " " + apt.getPatient().getLastName());
                appointmentData.put("patientId", apt.getPatient().getPatientId());
                cleanAppointments.add(appointmentData);
            }
            return ResponseEntity.ok(cleanAppointments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get specific appointment - Only their own
    @GetMapping("/appointments/{appointmentId}")
    public ResponseEntity<?> getDoctorAppointmentById(
            @PathVariable Long appointmentId,
            Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);
            Appointment apt = doctorService.getDoctorAppointmentById(appointmentId, authenticatedDoctorId, authenticatedDoctorId);

            List<Map<String, Object>> cleanAppointments = new ArrayList<>();
            Map<String, Object> appointmentData = new HashMap<>();
            appointmentData.put("appointmentId", apt.getId());
            appointmentData.put("date", apt.getAppointmentDate());
            appointmentData.put("time", apt.getAppointmentTime());
            appointmentData.put("patientName", apt.getPatient().getFirstName() + " " + apt.getPatient().getLastName());
            appointmentData.put("patientId", apt.getPatient().getPatientId());
            cleanAppointments.add(appointmentData);

            return ResponseEntity.ok(cleanAppointments);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/appointments/{appointmentId}/complete")
    public ResponseEntity<?> completeAppointment(
            @PathVariable Long appointmentId,
            Authentication authentication) {
        try {
            Long authenticatedDoctorId = getAuthenticatedDoctorId(authentication);

            Appointment appointment = doctorService.completeAppointment(appointmentId, authenticatedDoctorId);
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

}