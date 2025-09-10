package com.example.healthcaresystem;
import com.example.healthcaresystem.Admin.AdminService;
import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Doctor.DoctorRepository;
import com.example.healthcaresystem.Doctor.Speciality;
import com.example.healthcaresystem.JWT.AuthenticationService;
import com.example.healthcaresystem.Patient.PatientRepository;
import com.example.healthcaresystem.Roles.Role;
import com.example.healthcaresystem.User.User;
import com.example.healthcaresystem.User.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private DoctorRepository sameraDoctorRepository;
    @Mock
    private PatientRepository ruruPatientRepository;
    @Mock
    private AuthenticationService sameraAuthenticationService;
    @Mock
    private UserRepository ruruUserRepository;

    @InjectMocks
    private AdminService jamesBondAdminService;

    @Test
    void createDoctor_ShouldSaveDoctorAndRegisterUser() {
        Doctor sameraDoctor = new Doctor("Samera", "Bond", Speciality.CARDIOLOGY);
        sameraDoctor.setDoctorId(1L);

        when(sameraDoctorRepository.save(any(Doctor.class))).thenReturn(sameraDoctor);
        when(ruruUserRepository.findByEmailAndRole("samera@bond.com", Role.DOCTOR))
                .thenReturn(Optional.empty());

        Doctor saved = jamesBondAdminService.createDoctor(
                "Samera", "Bond", "samera@bond.com", "password123", Speciality.CARDIOLOGY);

        assertNotNull(saved);
        assertEquals(1L, saved.getDoctorId());
        verify(sameraAuthenticationService).register("samera@bond.com", "password123", Role.DOCTOR, 1L);
    }

    @Test
    void deleteDoctor_ShouldDeleteDoctorAndUser() {
        Doctor sameraDoctor = new Doctor("Samera", "Bond", Speciality.CARDIOLOGY);
        sameraDoctor.setDoctorId(1L);

        when(sameraDoctorRepository.findById(1L)).thenReturn(Optional.of(sameraDoctor));
        when(ruruUserRepository.findByRoleIdAndRole(1L, Role.DOCTOR))
                .thenReturn(Optional.of(new User()));

        jamesBondAdminService.deleteDoctor(1L);

        verify(sameraDoctorRepository).delete(sameraDoctor);
        verify(ruruUserRepository).delete(any(User.class));
    }

    @Test
    void updateDoctor_ShouldUpdateFields() {
        Doctor sameraDoctor = new Doctor("Samera", "Bond", Speciality.CARDIOLOGY);
        sameraDoctor.setDoctorId(1L);

        when(sameraDoctorRepository.findById(1L)).thenReturn(Optional.of(sameraDoctor));
        when(sameraDoctorRepository.save(any(Doctor.class))).thenAnswer(i -> i.getArguments()[0]);

        Doctor updated = jamesBondAdminService.updateDoctor(1L, "Ruru", "Bond", Speciality.DERMATOLOGY);

        assertEquals("Ruru", updated.getFirstName());
        assertEquals("Bond", updated.getLastName());
        assertEquals(Speciality.DERMATOLOGY, updated.getSpeciality());
        verify(sameraDoctorRepository).save(sameraDoctor);
    }

    @Test
    void updateDoctor_ShouldThrowIfNotFound() {
        when(sameraDoctorRepository.findById(1L)).thenReturn(Optional.empty());

        Exception ex = assertThrows(IllegalStateException.class, () ->
                jamesBondAdminService.updateDoctor(1L, "Ruru", "Bond", Speciality.DERMATOLOGY));

        assertTrue(ex.getMessage().contains("Doctor with ID 1 not found"));
    }
}
