package com.example.healthcaresystem.Logging;
// AppointmentLoggingAspect.java

import com.example.healthcaresystem.Appointment.Appointment;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Aspect
@Component
public class AppointmentLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(AppointmentLoggingAspect.class);

    // Log successful bookings
    @AfterReturning(pointcut = "execution(* com.example.healthcaresystem.Patient.PatientService.bookAppointment(..))",
            returning = "appointment")
    public void logBookingSuccess(Appointment appointment) {
        log.info("Appointment booked: Dr. {} with Patient {} on {} at {}",
                appointment.getDoctor().getLastName(),
                appointment.getPatient().getFirstName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime());
    }

    // Log double booking attempts
    @AfterThrowing(pointcut = "execution(* com.example.healthcaresystem.Patient.PatientService.bookAppointment(..))",
            throwing = "ex")
    public void logBookingFailure(Exception ex) {
        if (ex.getMessage().contains("Time slot already taken")) {
            log.warn("Double booking attempt prevented: {}", ex.getMessage());
        }
    }
}
