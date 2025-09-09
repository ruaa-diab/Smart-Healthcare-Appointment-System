package com.example.healthcaresystem.Logging;
// AppointmentLoggingAspect.java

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

    private static final Logger logger = LoggerFactory.getLogger(AppointmentLoggingAspect.class);

    // Log successful appointment booking
    @AfterReturning(value = "execution(* com.example.healthcaresystem.Patient.PatientService.bookAppointment(..))",
            returning = "appointment")
    public void logSuccessfulBooking(JoinPoint joinPoint, Object appointment) {
        Object[] args = joinPoint.getArgs();
        Long patientId = (Long) args[0];
        Long doctorId = (Long) args[1];
        LocalDate date = (LocalDate) args[2];
        LocalTime time = (LocalTime) args[3];

        logger.info("APPOINTMENT BOOKED: Patient ID {} successfully booked appointment with Doctor ID {} at {} on {}",
                patientId, doctorId, time, date);
    }

    // Log double booking attempts
    @AfterThrowing(value = "execution(* com.example.healthcaresystem.Patient.PatientService.bookAppointment(..))",
            throwing = "exception")
    public void logDoubleBookingAttempt(JoinPoint joinPoint, Exception exception) {
        if (exception instanceof IllegalStateException &&
                exception.getMessage().contains("Time slot already taken")) {

            Object[] args = joinPoint.getArgs();
            Long patientId = (Long) args[0];
            Long doctorId = (Long) args[1];
            LocalDate date = (LocalDate) args[2];
            LocalTime time = (LocalTime) args[3];

            logger.warn("DOUBLE BOOKING ATTEMPT: Patient ID {} tried to book already taken slot with Doctor ID {} at {} on {} - {}",
                    patientId, doctorId, time, date, exception.getMessage());
        }
    }

    // Log appointment cancellations
    @AfterReturning("execution(* com.example.healthcaresystem.Patient.PatientService.cancelAppointment(..))")
    public void logAppointmentCancellation(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        Long appointmentId = (Long) args[0];
        Long patientId = (Long) args[1];

        logger.info("APPOINTMENT CANCELLED: Patient ID {} cancelled appointment ID {}",
                patientId, appointmentId);
    }

    // Log failed cancellation attempts
    @AfterThrowing(value = "execution(* com.example.healthcaresystem.Patient.PatientService.cancelAppointment(..))",
            throwing = "exception")
    public void logFailedCancellation(JoinPoint joinPoint, Exception exception) {
        Object[] args = joinPoint.getArgs();
        Long appointmentId = (Long) args[0];
        Long patientId = (Long) args[1];

        logger.error("CANCELLATION FAILED: Patient ID {} failed to cancel appointment ID {} - {}",
                patientId, appointmentId, exception.getMessage());
    }

    // Log slot availability checks
    @AfterReturning(value = "execution(* com.example.healthcaresystem.Patient.PatientService.isSlotAvailable(..))",
            returning = "available")
    public void logSlotAvailabilityCheck(JoinPoint joinPoint, boolean available) {
        Object[] args = joinPoint.getArgs();
        Long doctorId = (Long) args[0];
        LocalDate date = (LocalDate) args[1];
        LocalTime time = (LocalTime) args[2];

        logger.debug("SLOT CHECK: Doctor ID {} at {} on {} - Available: {}",
                doctorId, time, date, available);
    }
}
