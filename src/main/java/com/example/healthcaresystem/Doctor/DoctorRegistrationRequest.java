package com.example.healthcaresystem.Doctor;

import lombok.Data;

@Data
public class DoctorRegistrationRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private Speciality speciality;
}
