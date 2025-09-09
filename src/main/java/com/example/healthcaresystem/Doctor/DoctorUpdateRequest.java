package com.example.healthcaresystem.Doctor;


import lombok.Data;

@Data
public class DoctorUpdateRequest {
    private String firstName;
    private String lastName;
    private Speciality speciality;

    public DoctorUpdateRequest() {}

    public DoctorUpdateRequest(String firstName, String lastName, Speciality speciality) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.speciality = speciality;
    }
}