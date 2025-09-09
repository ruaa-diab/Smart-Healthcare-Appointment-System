package com.example.healthcaresystem.Doctor;

import com.example.healthcaresystem.MedicalRecord.LabResultRequest;
import com.example.healthcaresystem.MedicalRecord.MedicalNoteRequest;
import com.example.healthcaresystem.MedicalRecord.MedicalRecord;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Prescription.Prescription;
import com.example.healthcaresystem.Prescription.PrescriptionRequest;
import com.example.healthcaresystem.Prescription.PrescriptionUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    // Get doctor profile
    @GetMapping("/profile/{doctorId}")
    public ResponseEntity<?> getDoctorProfile(@PathVariable Long doctorId) {
        try {
            Doctor doctor = doctorService.getDoctorById(doctorId);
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

    // Add medical note
    @PostMapping("/patients/{patientId}/notes")
    public ResponseEntity<?> addMedicalNote(
            @PathVariable Long patientId,
            @RequestBody MedicalNoteRequest request) {
        try {
            // Service handles safe key generation
            MedicalRecord record = doctorService.addMedicalNote(
                    patientId,
                    request.getDoctorId(),
                    request.getNoteContent()
            );
            return ResponseEntity.ok(record); // Return updated medical record
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Add lab result
    @PostMapping("/patients/{patientId}/lab-results")
    public ResponseEntity<?> addLabResult(
            @PathVariable Long patientId,
            @RequestBody LabResultRequest request) {
        try {
            MedicalRecord record = doctorService.addLabResult(
                    patientId,
                    request.getTestType(),
                    request.getResult()
            );
            return ResponseEntity.ok(record); // Return updated medical record
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Create prescription
    @PostMapping("/patients/{patientId}/prescriptions")
    public ResponseEntity<?> createPrescription(
            @PathVariable Long patientId,
            @RequestBody PrescriptionRequest request) {
        try {
            Prescription prescription = doctorService.createPrescription(
                    patientId,
                    request.getDoctorId(),
                    request.getMedications()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(prescription);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Get prescriptions by doctor
    @GetMapping("/prescriptions/my/{doctorId}")
    public ResponseEntity<?> getMyPrescriptions(@PathVariable Long doctorId) {
        try {
            List<Prescription> prescriptions = doctorService.getPrescriptionsByDoctor(doctorId);
            return ResponseEntity.ok(prescriptions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get prescriptions for a patient
    @GetMapping("/patients/{patientId}/prescriptions")
    public ResponseEntity<?> getPatientPrescriptions(@PathVariable Long patientId) {
        try {
            List<Prescription> prescriptions = doctorService.getPrescriptionsByPatient(patientId);
            return ResponseEntity.ok(prescriptions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Update prescription
    @PutMapping("/prescriptions/{prescriptionId}")
    public ResponseEntity<?> updatePrescription(
            @PathVariable String prescriptionId,
            @RequestBody PrescriptionUpdateRequest request) {
        try {
            Prescription prescription = doctorService.updatePrescription(
                    prescriptionId,
                    request.getMedications()
            );
            return ResponseEntity.ok(prescription);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Mark prescription as completed
    @PutMapping("/prescriptions/{prescriptionId}/complete")
    public ResponseEntity<?> completePrescription(@PathVariable String prescriptionId) {
        try {
            Prescription prescription = doctorService.completePrescription(prescriptionId);
            return ResponseEntity.ok(prescription);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Cancel prescription
    @PutMapping("/prescriptions/{prescriptionId}/cancel")
    public ResponseEntity<?> cancelPrescription(@PathVariable String prescriptionId) {
        try {
            Prescription prescription = doctorService.cancelPrescription(prescriptionId);
            return ResponseEntity.ok(prescription);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get prescription by ID
    @GetMapping("/prescriptions/{prescriptionId}")
    public ResponseEntity<?> getPrescription(@PathVariable String prescriptionId) {
        try {
            Prescription prescription = doctorService.getPrescriptionById(prescriptionId);
            return ResponseEntity.ok(prescription);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}