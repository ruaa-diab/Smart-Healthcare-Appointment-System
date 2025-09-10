package com.example.healthcaresystem;

import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Doctor.DoctorRepository;
import com.example.healthcaresystem.Doctor.Speciality;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRepository;
import com.example.healthcaresystem.Patient.PatientService;
import com.example.healthcaresystem.Appointment.Appointment;
import com.example.healthcaresystem.Appointment.AppointmentRepository;
import com.example.healthcaresystem.MedicalRecord.MedicalRecordRepository;
import com.example.healthcaresystem.Prescription.PrescriptionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private MedicalRecordRepository medicalRecordRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @InjectMocks
    private PatientService patientService;

    @Test
    public Appointment bookAppointment(Long doctorId, Long patientId, LocalDate appointmentDate, LocalTime appointmentTime) {
        // Find doctor
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor not found with ID " + doctorId));

        // Find patient
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient not found with ID " + patientId));

        // Check if patient already has an appointment at that time
        Optional<Appointment> existingPatientAppointment =
                appointmentRepository.findByPatientPatientIdAndAppointmentDateAndAppointmentTime(
                        patientId, appointmentDate, appointmentTime);

        if (existingPatientAppointment.isPresent()) {
            throw new IllegalStateException(
                    "Patient " + patient.getFirstName() + " already has an appointment at " + appointmentTime);
        }

        // Check if doctor already has an appointment at that time
        Optional<Appointment> existingDoctorAppointment =
                appointmentRepository.findByDoctorAndAppointmentDateAndAppointmentTime(
                        doctor, appointmentDate, appointmentTime);

        if (existingDoctorAppointment.isPresent()) {
            throw new IllegalStateException(
                    "Time slot already taken for Dr. " + doctor.getLastName() + " at " + appointmentTime);
        }

        // Create and save appointment
        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentDate(appointmentDate);
        appointment.setAppointmentTime(appointmentTime);

        return appointmentRepository.save(appointment);
    }

}
