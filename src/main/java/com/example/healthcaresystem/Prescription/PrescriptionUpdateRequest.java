package com.example.healthcaresystem.Prescription;

import lombok.Data;
import java.util.List;

@Data
public class PrescriptionUpdateRequest {
    private List<String> medications;

    public PrescriptionUpdateRequest() {}

    public PrescriptionUpdateRequest(List<String> medications) {
        this.medications = medications;
    }
}