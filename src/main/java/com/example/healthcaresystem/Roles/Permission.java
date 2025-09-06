package com.example.healthcaresystem.Roles;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum Permission {
    PATIENT_READ("patient:read"),
    PATIENT_CREATE("patient:create"),
    PATIENT_UPDATE("patient:update"),
    PATIENT_DELETE("patient:delete"),

    //now doctor permissions
    DOCTOR_READ("doctor:read"),
    DOCTOR_CREATE("doctor:create"),
    DOCTOR_UPDATE("doctor:update"),
    DOCTOR_DELETE("doctor:delete"),

    //appointment
    // Appointment permissions
    APPOINTMENT_READ("appointment:read"),
    APPOINTMENT_CREATE("appointment:create"),
    APPOINTMENT_UPDATE("appointment:update"),
    APPOINTMENT_DELETE("appointment:delete"),

    // Medical Record permissions
    MEDICAL_RECORD_READ("medical_record:read"),
    MEDICAL_RECORD_CREATE("medical_record:create"),
    MEDICAL_RECORD_UPDATE("medical_record:update"),
    MEDICAL_RECORD_DELETE("medical_record:delete"),

    // Prescription permissions
    PRESCRIPTION_READ("prescription:read"),
    PRESCRIPTION_CREATE("prescription:create"),
    PRESCRIPTION_UPDATE("prescription:update"),
    PRESCRIPTION_DELETE("prescription:delete");

    @Getter
    private final String Permission;









    }
