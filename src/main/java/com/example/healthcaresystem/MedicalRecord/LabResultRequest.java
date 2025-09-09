package com.example.healthcaresystem.MedicalRecord;
import lombok.Data;

@Data
public class LabResultRequest {
    private String testType;
    private String result;

    public LabResultRequest() {}

    public LabResultRequest(String testType, String result) {
        this.testType = testType;
        this.result = result;
    }
}
