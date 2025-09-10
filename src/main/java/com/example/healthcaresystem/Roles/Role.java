package com.example.healthcaresystem.Roles;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.example.healthcaresystem.Roles.Permission.*;

@RequiredArgsConstructor
public enum Role {

    PATIENT(Set.of(
            // Patient can read and update their own profile
            PATIENT_READ,
            PATIENT_UPDATE,

            // Appointment permissions
            APPOINTMENT_CREATE,
            APPOINTMENT_DELETE,
            APPOINTMENT_UPDATE,
            APPOINTMENT_READ,

            // Patient can view their own medical records
            MEDICAL_RECORD_READ,

            // Patient can view their own prescriptions
            PRESCRIPTION_READ
    )),

    DOCTOR(Set.of(
            PATIENT_READ,
            PATIENT_UPDATE,
            //SO A DOCTOR CAN SEE PATIENT DETAILS And update his/her medical records

            APPOINTMENT_READ,
            APPOINTMENT_UPDATE,
            MEDICAL_RECORD_CREATE,
            MEDICAL_RECORD_READ,
            MEDICAL_RECORD_UPDATE,

            PRESCRIPTION_READ,
            PRESCRIPTION_CREATE,
            PRESCRIPTION_UPDATE
    )),

    ADMIN(Set.of(
            PATIENT_READ,
            PATIENT_CREATE,
            PATIENT_UPDATE,
            PATIENT_DELETE,

            DOCTOR_READ,
            DOCTOR_CREATE,
            DOCTOR_DELETE,
            DOCTOR_UPDATE,

            APPOINTMENT_READ,
            APPOINTMENT_CREATE,
            APPOINTMENT_DELETE,
            APPOINTMENT_UPDATE,

            MEDICAL_RECORD_READ,
            MEDICAL_RECORD_CREATE,
            MEDICAL_RECORD_DELETE,
            MEDICAL_RECORD_UPDATE,

            PRESCRIPTION_READ,
            PRESCRIPTION_CREATE,
            PRESCRIPTION_DELETE,
            PRESCRIPTION_UPDATE
    ));

    @Getter
    private final Set<Permission> permissions;

    //now because user class can't see permissions we have to turn it into granted authoroties.

    public List<SimpleGrantedAuthority> getAuthorities(){
        var authorities=getPermissions()
                .stream()
                .map(permission -> new SimpleGrantedAuthority(permission.getPermission()))
                .collect(Collectors.toList());
        authorities.add(new SimpleGrantedAuthority("ROLE_"+this.name()));
        return authorities;
    }

}