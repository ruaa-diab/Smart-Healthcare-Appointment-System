// MedicalRecord.java
package com.example.healthcaresystem.MedicalRecord;

import com.example.healthcaresystem.Prescription.Prescription;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.*;

@Data
@Document(collection = "medical_records")
public class MedicalRecord {

    @Id  // This annotation was missing
    private String id;
    private long patientId;

    // Keep your Map approach - it's good for MongoDB
    private Map<String, String> notes; // key: "doctorId_timestamp", value: actual note
    private Map<String, String> labResults; // key: "testType_date", value: results
    private List<Prescription> prescriptions; // Embedded prescriptions

    // Add some metadata
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MedicalRecord() {
        this.notes = new HashMap<>();
        this.labResults = new HashMap<>();
        this.prescriptions = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public MedicalRecord(long patientId) {
        this();
        this.patientId = patientId;
    }

    // Helper methods for easier data management
    public void addNote(long doctorId, String noteContent) {
        String key = doctorId + "_" + LocalDateTime.now().toString();
        this.notes.put(key, noteContent);
        this.updatedAt = LocalDateTime.now();
    }

    public void addLabResult(String testType, String result) {
        String key = testType + "_" + LocalDateTime.now().toLocalDate().toString();
        this.labResults.put(key, result);
        this.updatedAt = LocalDateTime.now();
    }

    public void addPrescription(Prescription prescription) {
        this.prescriptions.add(prescription);
        this.updatedAt = LocalDateTime.now();
    }


}
