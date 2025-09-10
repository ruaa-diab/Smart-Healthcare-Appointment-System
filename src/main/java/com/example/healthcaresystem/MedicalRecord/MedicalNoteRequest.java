package com.example.healthcaresystem.MedicalRecord;

import lombok.Data;

@Data
public class MedicalNoteRequest {

    private String noteContent;

    public MedicalNoteRequest() {}

    public MedicalNoteRequest(String noteContent) {

        this.noteContent = noteContent;
    }
}