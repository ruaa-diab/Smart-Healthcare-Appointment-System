package com.example.healthcaresystem.Patient;

import com.example.healthcaresystem.Appointment.Appointment;
import com.example.healthcaresystem.Appointment.AppointmentRepository;
import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Doctor.DoctorRepository;
import com.example.healthcaresystem.Doctor.Speciality;
import com.example.healthcaresystem.Doctor.WeekDays;
import com.example.healthcaresystem.MedicalRecord.MedicalRecord;
import com.example.healthcaresystem.MedicalRecord.MedicalRecordRepository;
import com.example.healthcaresystem.Prescription.Prescription;
import com.example.healthcaresystem.Prescription.PrescriptionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;


    public PatientService(PatientRepository patientRepository, DoctorRepository doctorRepository, AppointmentRepository appointmentRepository, MedicalRecordRepository medicalRecordRepository, PrescriptionRepository prescriptionRepository) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    // Get patient by ID
    public Patient getPatientById(Long patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient not found with ID: " + patientId));
    }

    // Search doctors by specialty
    public List<Doctor> searchDoctorsBySpecialty(Speciality speciality) {
        List<Doctor> doctors = doctorRepository.findBySpeciality(speciality);
        if (doctors.isEmpty()) {
            throw new IllegalStateException("No doctors found for specialty: " + speciality);
        }
        return doctors;
    }

    // Get all doctors
    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = doctorRepository.findAll();
        if (doctors.isEmpty()) {
            throw new IllegalStateException("No doctors found");
        }
        return doctors;
    }

    // Get doctor by ID
    public Doctor getDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor not found with ID: " + doctorId));
    }

    // Check if time slot is available
    public boolean isSlotAvailable(Long doctorId, LocalDate date, LocalTime time) {
        Doctor doctor = getDoctorById(doctorId);

        // Check if appointment already exists
        boolean appointmentExists = appointmentRepository.existsByDoctorAndAppointmentDateAndAppointmentTime(
                doctor, date, time);

        if (appointmentExists) {
            return false;
        }

        // Check if doctor has this time slot available
        WeekDays dayOfWeek = WeekDays.valueOf(date.getDayOfWeek().name());
        return doctor.getAvailableSlot(dayOfWeek, time);
    }

    // Book appointment with double-booking prevention
    @Transactional
    public Appointment bookAppointment(Long patientId, Long doctorId, LocalDate date, LocalTime time) {
        // Validate inputs
        if (date == null) {
            throw new IllegalArgumentException("Appointment date cannot be null");
        }
        if (time == null) {
            throw new IllegalArgumentException("Appointment time cannot be null");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot book appointment in the past");
        }

        // Get patient and doctor
        Patient patient = getPatientById(patientId);
        Doctor doctor = getDoctorById(doctorId);

        // Check availability (prevents double booking)
        if (!isSlotAvailable(doctorId, date, time)) {
            throw new IllegalStateException("Time slot already taken or not available for Dr. " +
                    doctor.getFirstName() + " " + doctor.getLastName() + " at " + time + " on " + date);
        }

        // Create and save appointment
        Appointment appointment = new Appointment(doctor, patient, false, date, time);
        return appointmentRepository.save(appointment);
    }

    // Get patient's appointments
    public List<Appointment> getPatientAppointments(Long patientId) {
        // Verify patient exists
        getPatientById(patientId);

        List<Appointment> appointments = appointmentRepository.findByPatientPatientId(patientId);
        if (appointments.isEmpty()) {
            throw new IllegalStateException("No appointments found for patient ID: " + patientId);
        }
        return appointments;
    }

    // Get patient's upcoming appointments
    public List<Appointment> getPatientUpcomingAppointments(Long patientId) {
        getPatientById(patientId);

        return appointmentRepository.findByPatientPatientIdAndAppointmentDateGreaterThanEqual(
                patientId, LocalDate.now());
    }

    // Cancel appointment
    @Transactional
    public void cancelAppointment(Long appointmentId, Long patientId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalStateException("Appointment not found with ID: " + appointmentId));

        // Verify this appointment belongs to the patient
        if (!appointment.getPatient().getPatientId().equals(patientId)) {
            throw new IllegalStateException("This appointment does not belong to patient ID: " + patientId);
        }

        // Check if appointment can be cancelled (not completed and not in the past)
        if (appointment.isCompleted()) {
            throw new IllegalStateException("Cannot cancel completed appointment");
        }

        if (appointment.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Cannot cancel past appointments");
        }

        appointmentRepository.delete(appointment);
    }

    // View patient's medical records
    public MedicalRecord getPatientMedicalRecord(Long patientId) {
        // Verify patient exists
        getPatientById(patientId);

        Optional<MedicalRecord> record = medicalRecordRepository.findByPatientId(patientId);
        if (record.isEmpty()) {
            throw new IllegalStateException("No medical records found for patient ID: " + patientId);
        }
        return record.get();
    }

    // Get patient's prescriptions
    public List<Prescription> getPatientPrescriptions(Long patientId) {
        // Verify patient exists
        getPatientById(patientId);

        List<Prescription> prescriptions = prescriptionRepository.findByPatientId(patientId);
        if (prescriptions.isEmpty()) {
            throw new IllegalStateException("No prescriptions found for patient ID: " + patientId);
        }
        return prescriptions;
    }

    // Get patient's active prescriptions
    public List<Prescription> getPatientActivePrescriptions(Long patientId) {
        getPatientById(patientId);

        return prescriptionRepository.findByPatientIdAndStatus(patientId, "ACTIVE");
    }

    // Get available time slots for a doctor on a specific date
    public List<LocalTime> getAvailableSlots(Long doctorId, LocalDate date) {
        Doctor doctor = getDoctorById(doctorId);
        WeekDays dayOfWeek = WeekDays.valueOf(date.getDayOfWeek().name());

        // Get doctor's available time slots for the day
        List<LocalTime> allSlots = doctor.getTimeSlots().stream()
                .filter(slot -> slot.getDayOfWeek() == dayOfWeek)
                .map(slot -> slot.getAvailableTime())
                .collect(Collectors.toList());

        // Filter out booked slots
        List<LocalTime> bookedSlots = appointmentRepository
                .findByDoctorAndAppointmentDate(doctor, date)
                .stream()
                .map(Appointment::getAppointmentTime)
                .collect(Collectors.toList());

        // Return available slots
        return allSlots.stream()
                .filter(slot -> !bookedSlots.contains(slot))
                .collect(Collectors.toList());
    }

    // Get appointment by ID (with patient verification)
    public Appointment getAppointmentById(Long appointmentId, Long patientId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalStateException("Appointment not found with ID: " + appointmentId));

        // Verify this appointment belongs to the patient
        if (!appointment.getPatient().getPatientId().equals(patientId)) {
            throw new IllegalStateException("This appointment does not belong to patient ID: " + patientId);
        }

        return appointment;
    }

    // Update patient profile
    @Transactional
    public Patient updatePatientProfile(Long patientId, String firstName, String lastName,
                                        LocalDate dateOfBirth, String phoneNumber) {
        Patient patient = getPatientById(patientId);

        if (firstName != null && !firstName.trim().isEmpty()) {
            patient.setFirstName(firstName);
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            patient.setLastName(lastName);
        }
        if (dateOfBirth != null) {
            patient.setDateOfBirth(dateOfBirth);
        }
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            patient.setPhoneNumber(phoneNumber);
        }

        return patientRepository.save(patient);
    }
}
