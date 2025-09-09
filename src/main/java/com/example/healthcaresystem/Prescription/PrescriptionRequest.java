package com.example.healthcaresystem.Prescription;


import lombok.Data;
import java.util.List;

@Data
public class PrescriptionRequest {
    private Long doctorId;
    private List<String> medications;

    public PrescriptionRequest() {}

    public PrescriptionRequest(Long doctorId, List<String> medications) {
        this.doctorId = doctorId;
        this.medications = medications;
    }
}