package com.example.healthcaresystem;

import com.example.healthcaresystem.Appointment.Appointment;
import com.example.healthcaresystem.Appointment.AppointmentRepository;
import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Doctor.DoctorRepository;
import com.example.healthcaresystem.Doctor.DoctorTimeSlot;
import com.example.healthcaresystem.Doctor.WeekDays;
import com.example.healthcaresystem.MedicalRecord.MedicalRecord;
import com.example.healthcaresystem.MedicalRecord.MedicalRecordRepository;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRepository;
import com.example.healthcaresystem.Patient.PatientService;
import com.example.healthcaresystem.Prescription.Prescription;
import com.example.healthcaresystem.Prescription.PrescriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PatientServiceTest {

    private PatientRepository patientRepository;
    private DoctorRepository doctorRepository;
    private AppointmentRepository appointmentRepository;
    private MedicalRecordRepository medicalRecordRepository;
    private PrescriptionRepository prescriptionRepository;
    private PatientService patientService;

    @BeforeEach
    void setUp() {
        patientRepository = mock(PatientRepository.class);
        doctorRepository = mock(DoctorRepository.class);
        appointmentRepository = mock(AppointmentRepository.class);
        medicalRecordRepository = mock(MedicalRecordRepository.class);
        prescriptionRepository = mock(PrescriptionRepository.class);

        patientService = new PatientService(
                patientRepository,
                doctorRepository,
                appointmentRepository,
                medicalRecordRepository,
                prescriptionRepository
        );
    }

    @Test
    void testGetPatientAppointments_success() {
        Long patientId = 1L;
        Long authPatientId = 1L;

        Patient patient = new Patient();
        patient.setPatientId(patientId);

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(appointmentRepository.findByPatientPatientId(patientId))
                .thenReturn(List.of(appointment));

        List<Appointment> result = patientService.getPatientAppointments(patientId, authPatientId);
        assertEquals(1, result.size());
        verify(appointmentRepository).findByPatientPatientId(patientId);
    }

    @Test
    void testGetPatientAppointments_accessDenied() {
        assertThrows(IllegalStateException.class,
                () -> patientService.getPatientAppointments(1L, 2L));
    }

    @Test
    void testBookAppointment_success() {
        Long doctorId = 1L;
        Long patientId = 2L;
        LocalDate date = LocalDate.now().plusDays(1);
        LocalTime time = LocalTime.of(10, 0);
        Doctor doctor = new Doctor();
        doctor.setDoctorId(doctorId);

// Create time slots
        List<DoctorTimeSlot> timeSlots = new ArrayList<>();
        DoctorTimeSlot slot = new DoctorTimeSlot();
        slot.setDayOfWeek(WeekDays.valueOf(date.getDayOfWeek().name())); // match the test date
        slot.setAvailableTime(LocalTime.of(10, 0));
        timeSlots.add(slot);

        doctor.setTimeSlots((Set<DoctorTimeSlot>) timeSlots);

        Patient patient = new Patient();
        patient.setPatientId(patientId);

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(appointmentRepository.findByPatientPatientIdAndAppointmentDateAndAppointmentTime(patientId, date, time))
                .thenReturn(Optional.empty());
        when(appointmentRepository.findByDoctorAndAppointmentDate(doctor, date))
                .thenReturn(new ArrayList<>());

        Appointment appointment = new Appointment(doctor, patient, false, date, time);
        when(appointmentRepository.save(ArgumentMatchers.any(Appointment.class)))
                .thenReturn(appointment);

        Appointment booked = patientService.bookAppointment(doctorId, patientId, date, time);
        assertNotNull(booked);
        assertEquals(doctor, booked.getDoctor());
        assertEquals(patient, booked.getPatient());
    }

    @Test
    void testCancelAppointment_success() {
        Long appointmentId = 1L;
        Long patientId = 2L;
        Appointment appointment = new Appointment();
        Patient patient = new Patient();
        patient.setPatientId(patientId);
        appointment.setPatient(patient);
        appointment.setAppointmentDate(LocalDate.now().plusDays(1));
        appointment.setAppointmentTime(LocalTime.of(12, 0));

        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));

        patientService.cancelAppointment(appointmentId, patientId);
        verify(appointmentRepository).delete(appointment);
    }

    @Test
    void testCancelAppointment_accessDenied() {
        Long appointmentId = 1L;
        Appointment appointment = new Appointment();
        Patient patient = new Patient();
        patient.setPatientId(2L);
        appointment.setPatient(patient);

        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));

        assertThrows(IllegalStateException.class,
                () -> patientService.cancelAppointment(appointmentId, 3L));
    }

    @Test
    void testIsSlotAvailable_true() {
        Long doctorId = 1L;
        LocalDate date = LocalDate.now().plusDays(1);
        LocalTime slotTime = LocalTime.of(10, 0);

        Doctor doctor = new Doctor();
        doctor.setDoctorId(doctorId);
        List<com.example.healthcaresystem.Doctor.DoctorTimeSlot> timeSlots = new ArrayList<>();
        com.example.healthcaresystem.Doctor.DoctorTimeSlot ts = new com.example.healthcaresystem.Doctor.DoctorTimeSlot();
        ts.setDayOfWeek(WeekDays.valueOf(date.getDayOfWeek().name()));
        ts.setAvailableTime(slotTime);
        timeSlots.add(ts);
        doctor.setTimeSlots((Set<DoctorTimeSlot>) timeSlots);

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findByDoctorAndAppointmentDate(doctor, date)).thenReturn(new ArrayList<>());

        assertTrue(patientService.isSlotAvailable(doctorId, date, slotTime));
    }

}
