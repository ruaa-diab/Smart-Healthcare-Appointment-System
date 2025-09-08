package com.example.healthcaresystem.Patient;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PatientRegistrationRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private LocalDate dateOfBirth;
    private String phoneNumber;
}
