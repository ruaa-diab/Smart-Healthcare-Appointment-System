package com.example.healthcaresystem.MedicalRecord;

import lombok.Data;

@Data
public class MedicalNoteRequest {
    private Long doctorId;
    private String noteContent;

    public MedicalNoteRequest() {}

    public MedicalNoteRequest(Long doctorId, String noteContent) {
        this.doctorId = doctorId;
        this.noteContent = noteContent;
    }
}