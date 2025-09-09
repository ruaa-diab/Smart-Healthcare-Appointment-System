package com.example.healthcaresystem.Prescription;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "prescriptions")
public class Prescription {

    @Id  // This annotation was missing
    private String id;
    private List<String> meds;
    private long patientId;
    private long doctorId;
    private LocalDateTime prescribedAt;
    private String status; // "ACTIVE", "COMPLETED", "CANCELLED"

    public Prescription() {
        this.meds = new ArrayList<>();
        this.prescribedAt = LocalDateTime.now();
        this.status = "ACTIVE";
    }

    // Fixed constructor - was not copying the meds parameter
    public Prescription(List<String> meds, long patientId, long doctorId) {
        this.meds = new ArrayList<>(meds); // Fixed: actually copy the input
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.prescribedAt = LocalDateTime.now();
        this.status = "ACTIVE";
    }

    public Prescription(String id, List<String> meds, long patientId, long doctorId) {
        this.id = id;
        this.meds = new ArrayList<>(meds); // Fixed: actually copy the input
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.prescribedAt = LocalDateTime.now();
        this.status = "ACTIVE";
    }

    // Helper methods
    public void addMedication(String medication) {
        this.meds.add(medication);
    }

    public void removeMedication(String medication) {
        this.meds.remove(medication);
    }

    public void markCompleted() {
        this.status = "COMPLETED";
    }

    public void markCancelled() {
        this.status = "CANCELLED";
    }
}