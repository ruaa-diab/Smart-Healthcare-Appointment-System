package com.example.healthcaresystem.Prescription;


import lombok.Data;
import java.util.List;

@Data
public class PrescriptionRequest {
    private List<String> medications;

    public PrescriptionRequest() {}

    public PrescriptionRequest(List<String> medications) {
        this.medications = medications;
    }
}