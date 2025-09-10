package com.example.healthcaresystem.Admin;

import com.example.healthcaresystem.Doctor.*;
import com.example.healthcaresystem.JWT.AuthenticationService;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRepository;
import com.example.healthcaresystem.Roles.Role;
import com.example.healthcaresystem.User.UserRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Data
public class AdminService {
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
   private final AuthenticationService  authenticationService;
   private final UserRepository userRepository;



    @Autowired
    public AdminService(DoctorRepository doctorRepository, PatientRepository patientRepository, AuthenticationService authenticationService, UserRepository userRepository) {
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
    }


    @Cacheable(value = "doctorsCache", key = "'allDoctors'")

    public List<Doctor> getDoctors() {
        List<Doctor> doctors = this.doctorRepository.findAll();
        if (doctors.isEmpty()) {
            throw new IllegalStateException("There are no doctors yet");
        }
        return doctors;
    }

    @Cacheable(value = "doctorsCache", key = "#doctorId")

    public Doctor getDoctorById(Long doctorId) {
        return this.doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor with ID " + doctorId + " not found"));
    }

    @Transactional
    @CacheEvict(value = "doctorsCache", key = "'allDoctors'")

    public Doctor createDoctor(String firstName, String lastName, String email, String password, Speciality speciality) {

        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }

        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }

        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }

        if (speciality == null) {
            throw new IllegalArgumentException("Speciality is required");
        }

        if(this.userRepository.findByEmailAndRole(email, Role.DOCTOR).isPresent()){
            throw new IllegalStateException("this email was used before");
        }

        // Create and save doctor first
        Doctor doctor = new Doctor(firstName, lastName, speciality);
        Doctor savedDoctor = doctorRepository.save(doctor); // ID gets generated

        // Now create user with the generated doctor ID
        authenticationService.register(
                email,
                password,
                Role.DOCTOR,
                savedDoctor.getDoctorId() // Now this has the actual ID!
        );

        // Return the saved doctor
        return savedDoctor;
    }
    @CachePut(value = "doctorsCache", key = "#doctorId")
    @CacheEvict(value = "doctorsCache", key = "'allDoctors'")
    @Transactional
    public Doctor updateDoctor(Long doctorId, String firstName, String lastName, Speciality speciality) {
        Doctor doctor = getDoctorById(doctorId);

        if (firstName != null && !firstName.trim().isEmpty()) {
            doctor.setFirstName(firstName);
        }
        if (lastName != null && !lastName.trim().isEmpty()) {
            doctor.setLastName(lastName);
        }
        if (speciality != null) {
            doctor.setSpeciality(speciality);
        }

        return doctorRepository.save(doctor);
    }

    @Transactional
    @CacheEvict(value = "doctorsCache", allEntries = true)
    public void deleteDoctor(Long doctorId) {
        Doctor doctor = getDoctorById(doctorId);

        // Delete associated user account if exists
        this.userRepository.findByRoleIdAndRole(doctorId, Role.DOCTOR)
                .ifPresent(user -> this.userRepository.delete(user));

        this.doctorRepository.delete(doctor);
    }

    // PATIENT OPERATIONS

    @Cacheable(value = "patientsCache", key = "'allPatients'")
    public List<Patient> getPatients() {
        List<Patient> patients = this.patientRepository.findAll();
        if (patients.isEmpty()) {
            throw new IllegalStateException("There are no patients yet");
        }
        return patients;
    }

    @Cacheable(value = "patientsCache", key = "#patientId")
    public Patient getPatientById(Long patientId) {
        return this.patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient with ID " + patientId + " not found"));
    }

    @Transactional
    @CacheEvict(value = "patientsCache", key = "'allPatients'")
    public Patient createPatient(String firstName, String lastName, String email, String password,
                                 LocalDate dateOfBirth, String phoneNumber) {
        validatePatientInput(firstName, lastName, email, dateOfBirth, phoneNumber);

        if (this.userRepository.findByEmailAndRole(email, Role.PATIENT).isPresent()) {
            throw new IllegalStateException("This email was used before");
        }

        Patient patient = new Patient(firstName, lastName, dateOfBirth, phoneNumber);
        Patient savedPatient = patientRepository.save(patient);

        authenticationService.register(
                email,
                password,
                Role.PATIENT,
                savedPatient.getPatientId()
        );

        return savedPatient;
    }

    @CachePut(value = "patientsCache", key = "#patientId")
    @CacheEvict(value = "patientsCache", key = "'allPatients'")
    @Transactional
    public Patient updatePatient(Long patientId, String firstName, String lastName,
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

    @CacheEvict(value = "patientsCache", allEntries = true)
    @Transactional
    public void deletePatient(Long patientId) {
        Patient patient = getPatientById(patientId);

        // Delete associated user account if exists
        this.userRepository.findByRoleIdAndRole(patientId, Role.PATIENT)
                .ifPresent(user -> this.userRepository.delete(user));

        this.patientRepository.delete(patient);
    }

    private void validateDoctorInput(String firstName, String lastName, String email, Speciality speciality) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        if (speciality == null) {
            throw new IllegalArgumentException("Speciality is required");
        }
    }

    private void validatePatientInput(String firstName, String lastName, String email,
                                      LocalDate dateOfBirth, String phoneNumber) {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        if (dateOfBirth == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required");
        }
    }










    @CacheEvict(value = "doctorsCache", key = "#doctorId")
@Transactional
public Doctor addDoctorAvailability(Long doctorId, List<WeekDays> days,
                                    LocalTime startTime, LocalTime endTime,
                                    int intervalMinutes) {

    Doctor doctor = this.doctorRepository.findById(doctorId)
            .orElseThrow(() -> new IllegalStateException("Doctor not found with ID: " + doctorId));

    for (WeekDays day : days) {
        LocalTime time = startTime;

        while (!time.isAfter(endTime.minusMinutes(intervalMinutes))) {
            LocalTime currentTime = time; // effectively final for lambda

            // Check if slot already exists
            boolean exists = doctor.getTimeSlots().stream()
                    .anyMatch(slot -> slot.getDayOfWeek() == day && slot.getAvailableTime().equals(currentTime));

            if (!exists) {
                doctor.getTimeSlots().add(new DoctorTimeSlot(day, currentTime));
            }

            time = time.plusMinutes(intervalMinutes);
        }
    }

    return doctorRepository.save(doctor);
}
}

