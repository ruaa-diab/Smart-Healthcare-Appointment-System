package com.example.healthcaresystem.Doctor;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Speciality {
    ONCOLOGY,
    GENERAL_MEDICINE,
    ORTHOPEDICS,
    PEDIATRICS,
    DERMATOLOGY,
    GYNECOLOGY,
    CARDIOLOGY,
    NEUROLOGY,
    ENT,
    RADIOLOGY;

    @JsonCreator
    public static Speciality fromString(String key) {
        return key == null ? null : Speciality.valueOf(key.toUpperCase());
    }
}