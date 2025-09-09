package com.example.healthcaresystem.Patient;


import lombok.Data;
import java.time.LocalDate;

@Data
public class PatientUpdateRequest {
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String phoneNumber;

    public PatientUpdateRequest() {}

    public PatientUpdateRequest(String firstName, String lastName, LocalDate dateOfBirth, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.phoneNumber = phoneNumber;
    }
}