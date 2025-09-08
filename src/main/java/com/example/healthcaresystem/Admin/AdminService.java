package com.example.healthcaresystem.Admin;

import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Doctor.DoctorRepository;
import com.example.healthcaresystem.Doctor.Speciality;
import com.example.healthcaresystem.JWT.AuthenticationService;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRepository;
import com.example.healthcaresystem.Roles.Role;
import com.example.healthcaresystem.User.UserRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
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

    public List<Doctor> getDoctors(){
        List<Doctor> doctors=this.doctorRepository.findAll();
        if(doctors.isEmpty()){
            throw new IllegalStateException("there are no doctors yet");
        }
        return doctors;

    }

    @Transactional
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

    @Transactional
    public Patient createPatient(String firstName, String lastName, String email, String password,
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



}
