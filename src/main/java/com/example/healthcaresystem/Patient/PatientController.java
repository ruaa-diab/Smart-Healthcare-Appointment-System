package com.example.healthcaresystem.Patient;

import com.example.healthcaresystem.Appointment.Appointment;
import com.example.healthcaresystem.Appointment.AppointmentBookingRequest;
import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Doctor.Speciality;
import com.example.healthcaresystem.MedicalRecord.MedicalRecord;
import com.example.healthcaresystem.Prescription.Prescription;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    // Get patient profile
    @GetMapping("/profile/{patientId}")
    public ResponseEntity<?> getPatientProfile(@PathVariable Long patientId) {
        try {
            Patient patient = patientService.getPatientById(patientId);
            return ResponseEntity.ok(patient);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Update patient profile
    @PutMapping("/profile/{patientId}")
    public ResponseEntity<?> updatePatientProfile(
            @PathVariable Long patientId,
            @RequestBody PatientUpdateRequest request) {
        try {
            Patient patient = patientService.updatePatientProfile(
                    patientId,
                    request.getFirstName(),
                    request.getLastName(),
                    request.getDateOfBirth(),
                    request.getPhoneNumber()
            );
            return ResponseEntity.ok(patient);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // Search doctors by specialty
    @GetMapping("/doctors/search")
    public ResponseEntity<?> searchDoctorsBySpecialty(@RequestParam Speciality speciality) {
        try {
            List<Doctor> doctors = patientService.searchDoctorsBySpecialty(speciality);
            return ResponseEntity.ok(doctors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get all doctors
    @GetMapping("/doctors")
    public ResponseEntity<?> getAllDoctors() {
        try {
            List<Doctor> doctors = patientService.getAllDoctors();
            return ResponseEntity.ok(doctors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get doctor by ID
    @GetMapping("/doctors/{doctorId}")
    public ResponseEntity<?> getDoctorById(@PathVariable Long doctorId) {
        try {
            Doctor doctor = patientService.getDoctorById(doctorId);
            return ResponseEntity.ok(doctor);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get available slots for a doctor on a specific date
    @GetMapping("/doctors/{doctorId}/available-slots")
    public ResponseEntity<?> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            List<LocalTime> availableSlots = patientService.getAvailableSlots(doctorId, date);
            return ResponseEntity.ok(availableSlots);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Check if slot is available
    @GetMapping("/doctors/{doctorId}/check-availability")
    public ResponseEntity<?> checkSlotAvailability(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time) {
        try {
            boolean available = patientService.isSlotAvailable(doctorId, date, time);
            return ResponseEntity.ok(Map.of("available", available));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Book appointment
    @PostMapping("/appointments/book")
    public ResponseEntity<?> bookAppointment(@RequestBody AppointmentBookingRequest request) {
        try {
            Appointment appointment = patientService.bookAppointment(
                    request.getPatientId(),
                    request.getDoctorId(),
                    request.getAppointmentDate(),
                    request.getAppointmentTime()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while booking the appointment");
        }
    }

    // Get patient's appointments
    @GetMapping("/{patientId}/appointments")
    public ResponseEntity<?> getPatientAppointments(@PathVariable Long patientId) {
        try {
            List<Appointment> appointments = patientService.getPatientAppointments(patientId);
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get patient's upcoming appointments
    @GetMapping("/{patientId}/appointments/upcoming")
    public ResponseEntity<?> getPatientUpcomingAppointments(@PathVariable Long patientId) {
        try {
            List<Appointment> appointments = patientService.getPatientUpcomingAppointments(patientId);
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get appointment by ID
    @GetMapping("/{patientId}/appointments/{appointmentId}")
    public ResponseEntity<?> getAppointmentById(
            @PathVariable Long patientId,
            @PathVariable Long appointmentId) {
        try {
            Appointment appointment = patientService.getAppointmentById(appointmentId, patientId);
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Cancel appointment
    @DeleteMapping("/{patientId}/appointments/{appointmentId}")
    public ResponseEntity<?> cancelAppointment(
            @PathVariable Long patientId,
            @PathVariable Long appointmentId) {
        try {
            patientService.cancelAppointment(appointmentId, patientId);
            return ResponseEntity.ok(Map.of("message", "Appointment cancelled successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Get patient's medical records
    @GetMapping("/{patientId}/medical-records")
    public ResponseEntity<?> getPatientMedicalRecords(@PathVariable Long patientId) {
        try {
            MedicalRecord record = patientService.getPatientMedicalRecord(patientId);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get patient's prescriptions
    @GetMapping("/{patientId}/prescriptions")
    public ResponseEntity<?> getPatientPrescriptions(@PathVariable Long patientId) {
        try {
            List<Prescription> prescriptions = patientService.getPatientPrescriptions(patientId);
            return ResponseEntity.ok(prescriptions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get patient's active prescriptions
    @GetMapping("/{patientId}/prescriptions/active")
    public ResponseEntity<?> getPatientActivePrescriptions(@PathVariable Long patientId) {
        try {
            List<Prescription> prescriptions = patientService.getPatientActivePrescriptions(patientId);
            return ResponseEntity.ok(prescriptions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}