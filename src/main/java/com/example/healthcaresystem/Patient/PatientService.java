package com.example.healthcaresystem.Patient;

import com.example.healthcaresystem.Appointment.Appointment;
import com.example.healthcaresystem.Appointment.AppointmentRepository;
import com.example.healthcaresystem.Appointment.SlotAlreadyTakenException;
import org.springframework.dao.DataIntegrityViolationException;
import com.example.healthcaresystem.Doctor.*;
import com.example.healthcaresystem.MedicalRecord.MedicalRecord;
import com.example.healthcaresystem.MedicalRecord.MedicalRecordRepository;
import com.example.healthcaresystem.Prescription.Prescription;
import com.example.healthcaresystem.Prescription.PrescriptionRepository;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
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

    @Cacheable(value = "patientsCache", key = "#patientId")
    public Patient getPatientById(Long patientId, Long authenticatedPatientId) {
        if (!patientId.equals(authenticatedPatientId)) {
            throw new IllegalStateException("Access denied: You can only access your own profile");
        }
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient not found with ID: " + patientId));
    }

    // Internal method for service use only
    private Patient getPatientByIdInternal(Long patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient not found with ID: " + patientId));
    }

    @Cacheable(value = "doctorsCache", key = "#speciality.name()")
    public List<Doctor> searchDoctorsBySpecialty(Speciality speciality) {
        List<Doctor> doctors = doctorRepository.findBySpeciality(speciality);
        if (doctors.isEmpty()) {
            throw new IllegalStateException("No doctors found for specialty: " + speciality);
        }
        return doctors;
    }

    @Cacheable(value = "doctorsCache", key = "#speciality.name()")
    public List<Doctor> getAllDoctors() {
        List<Doctor> doctors = doctorRepository.findAll();
        if (doctors.isEmpty()) {
            throw new IllegalStateException("No doctors found");
        }
        return doctors;
    }

    @Cacheable(value = "doctorsCache", key = "#doctorId")
    public Doctor getDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor not found with ID: " + doctorId));
    }



    @Cacheable(value = "appointmentsCache", key = "'patient_' + #patientId + '_appointments'")
    public List<Appointment> getPatientAppointments(Long patientId, Long authenticatedPatientId) {
        // Ensure patient can only access their own appointments
        if (!patientId.equals(authenticatedPatientId)) {
            throw new IllegalStateException("Access denied: You can only view your own appointments");
        }

        // Verify patient exists
        getPatientByIdInternal(patientId);

        List<Appointment> appointments = appointmentRepository.findByPatientPatientId(patientId);
        if (appointments.isEmpty()) {
            throw new IllegalStateException("No appointments found for patient ID: " + patientId);
        }
        return appointments;
    }



    @Cacheable(value = "medicalRecordsCache", key = "#patientId")
    public MedicalRecord getPatientMedicalRecord(Long patientId, Long authenticatedPatientId) {
        // Ensure patient can only access their own medical records
        if (!patientId.equals(authenticatedPatientId)) {
            throw new IllegalStateException("Access denied: You can only view your own medical records");
        }

        // Verify patient exists
        getPatientByIdInternal(patientId);

        Optional<MedicalRecord> record = medicalRecordRepository.findByPatientId(patientId);
        if (record.isEmpty()) {
            throw new IllegalStateException("No medical records found for patient ID: " + patientId);
        }
        return record.get();
    }

    @Cacheable(value = "prescriptionsCache", key = "'patient_' + #patientId + '_prescriptions'")
    public List<Prescription> getPatientPrescriptions(Long patientId, Long authenticatedPatientId) {
        // Ensure patient can only access their own prescriptions
        if (!patientId.equals(authenticatedPatientId)) {
            throw new IllegalStateException("Access denied: You can only view your own prescriptions");
        }

        // Verify patient exists
        getPatientByIdInternal(patientId);

        List<Prescription> prescriptions = prescriptionRepository.findByPatientId(patientId);
        if (prescriptions.isEmpty()) {
            throw new IllegalStateException("No prescriptions found for patient ID: " + patientId);
        }
        return prescriptions;
    }

    @Cacheable(value = "prescriptionsCache", key = "'patient_' + #patientId + '_active_prescriptions'")
    public List<Prescription> getPatientActivePrescriptions(Long patientId, Long authenticatedPatientId) {
        // Ensure patient can only access their own prescriptions
        if (!patientId.equals(authenticatedPatientId)) {
            throw new IllegalStateException("Access denied: You can only view your own prescriptions");
        }

        getPatientByIdInternal(patientId);

        return prescriptionRepository.findByPatientIdAndStatus(patientId, "ACTIVE");
    }




    // Update patient profile - Patient can only update their own profile
    @Transactional
    @CachePut(value = "patientsCache", key = "#patientId")

    public Patient updatePatientProfile(Long patientId, String firstName, String lastName,
                                        LocalDate dateOfBirth, String phoneNumber, Long authenticatedPatientId) {
        // Ensure patient can only update their own profile
        if (!patientId.equals(authenticatedPatientId)) {
            throw new IllegalStateException("Access denied: You can only update your own profile");
        }

        Patient patient = getPatientByIdInternal(patientId);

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
    @Cacheable(value = "doctorsCache", key = "'doctor_' + #doctorId + '_slots_' + #date.toString()")

    public List<LocalTime> getAvailableSlots(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor not found"));

        WeekDays dayOfWeek = WeekDays.valueOf(date.getDayOfWeek().name());

        // All slots for that weekday
        List<LocalTime> allSlots = doctor.getTimeSlots().stream()
                .filter(slot -> slot.getDayOfWeek() == dayOfWeek)
                .map(DoctorTimeSlot::getAvailableTime)
                .toList();

        // Already booked
        List<LocalTime> bookedSlots = appointmentRepository
                .findByDoctorAndAppointmentDate(doctor, date)
                .stream()
                .map(Appointment::getAppointmentTime)
                .toList();

        // Remaining
        return allSlots.stream()
                .filter(slot -> !bookedSlots.contains(slot))
                .toList();
    }

    // Check slot availability
    public boolean isSlotAvailable(Long doctorId, LocalDate date, LocalTime time) {
        return getAvailableSlots(doctorId, date).contains(time);
    }

    // Book appointment - No need for separate patientId parameter
    @Transactional
    @CacheEvict(value = {"appointmentsCache", "doctorsCache"},
            key = "{'patient_' + #authenticatedPatientId + '_appointments', 'doctor_' + #doctorId + '_slots_' + #date.toString()}")
    public Appointment bookAppointment(Long doctorId, Long authenticatedPatientId,
                                       LocalDate date, LocalTime time) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor not found"));

        Patient patient = patientRepository.findById(authenticatedPatientId)
                .orElseThrow(() -> new IllegalStateException("Patient not found"));

        // Check if patient can book on this date (not in the past)
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalStateException("Cannot book appointments in the past");
        }

        // Prevent double booking
        if (!isSlotAvailable(doctorId, date, time)) {
            throw new SlotAlreadyTakenException(
                    "Time slot already taken for Dr. " + doctor.getLastName() + " at " + time);
        }

        // Check if patient already has appointment at this time
        boolean patientHasConflict = appointmentRepository
                .findByPatientPatientIdAndAppointmentDateAndAppointmentTime(
                        authenticatedPatientId, date, time).isPresent();

        if (patientHasConflict) {
            throw new IllegalStateException("You already have an appointment at this time");
        }

        Appointment appointment = new Appointment(doctor, patient, false, date, time);
        try {
            // flush now so a race with another booking fails here, inside this method,
            // instead of later at commit time
            return appointmentRepository.saveAndFlush(appointment);
        } catch (DataIntegrityViolationException e) {
            throw new SlotAlreadyTakenException(
                    "Time slot already taken for Dr. " + doctor.getLastName() + " at " + time);
        }
    }

    //  Cancel appointment - Only authenticated patient's own appointments
    @Transactional
    @CacheEvict(value = "appointmentsCache", key = "'patient_' + #authenticatedPatientId + '_appointments'")

    public void cancelAppointment(Long appointmentId, Long authenticatedPatientId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalStateException("Appointment not found"));

        // Verify this appointment belongs to the authenticated patient
        if (!appointment.getPatient().getPatientId().equals(authenticatedPatientId)) {
            throw new IllegalStateException("You can only cancel your own appointments");
        }

        // Optional: Prevent canceling appointments too close to the appointment time
        if (appointment.getAppointmentDate().equals(LocalDate.now()) &&
                appointment.getAppointmentTime().minusHours(2).isBefore(LocalTime.now())) {
            throw new IllegalStateException("Cannot cancel appointments less than 2 hours before the scheduled time");
        }

        appointmentRepository.delete(appointment);
    }


    @Cacheable(value = "appointmentsCache", key = "'appointment_' + #appointmentId")
    public Appointment getAppointmentById(Long appointmentId, Long patientId, Long authenticatedPatientId) {
        // Ensure patient can only access their own appointments
        if (!patientId.equals(authenticatedPatientId)) {
            throw new IllegalStateException("Access denied: You can only view your own appointments");
        }

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalStateException("Appointment not found with ID: " + appointmentId));

        // Verify this appointment belongs to the patient
        if (!appointment.getPatient().getPatientId().equals(patientId)) {
            throw new IllegalStateException("This appointment does not belong to patient ID: " + patientId);
        }

        return appointment;
    }


}