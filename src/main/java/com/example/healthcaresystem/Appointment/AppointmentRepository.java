package com.example.healthcaresystem.Appointment;

import com.example.healthcaresystem.Doctor.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment,Long> {
    // In AppointmentRepository, use:


    // Check for existing appointment (double booking prevention)
    boolean existsByDoctorAndAppointmentDateAndAppointmentTime(
            Doctor doctor, LocalDate date, LocalTime time);

    // Find appointments by patient
    List<Appointment> findByPatientPatientId(Long patientId);

    // Find upcoming appointments for patient
    List<Appointment> findByPatientPatientIdAndAppointmentDateGreaterThanEqual(
            Long patientId, LocalDate date);

    // Find appointments by doctor and date
    List<Appointment> findByDoctorAndAppointmentDate(Doctor doctor, LocalDate date);

    // Find appointments by doctor
    List<Appointment> findByDoctorDoctorId(Long doctorId);

    // Find today's appointments for doctor
    List<Appointment> findByDoctorDoctorIdAndAppointmentDate(Long doctorId, LocalDate date);

    // Find completed appointments
    List<Appointment> findByIsCompleted(boolean isCompleted);


    Optional<Object> findByPatientPatientIdAndAppointmentDateAndAppointmentTime(Long authenticatedPatientId, LocalDate date, LocalTime time);
}
