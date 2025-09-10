package com.example.healthcaresystem.Logging;

import com.example.healthcaresystem.Appointment.Appointment;
import com.example.healthcaresystem.Prescription.Prescription;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class HealthcareLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(HealthcareLoggingAspect.class);

    // Log successful appointment bookings
    @AfterReturning(pointcut = "execution(* com.example.healthcaresystem.Patient.PatientService.bookAppointment(..))",
            returning = "appointment")
    public void logAppointmentBookingSuccess(Appointment appointment) {
        log.info("Appointment successfully booked - Patient: {} {} with Dr. {} {} on {} at {}, Appointment ID: {}",
                appointment.getPatient().getFirstName(),
                appointment.getPatient().getLastName(),
                appointment.getDoctor().getFirstName(),
                appointment.getDoctor().getLastName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getId());
    }

    // Log appointment booking attempts
    @Before("execution(* com.example.healthcaresystem.Patient.PatientService.bookAppointment(..))")
    public void logAppointmentBookingAttempt(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        log.info("Attempting to book appointment - Doctor ID: {}, Patient ID: {}, Date: {}, Time: {}",
                args[0], args[1], args[2], args[3]);
    }

    // Log appointment booking failures
    @AfterThrowing(pointcut = "execution(* com.example.healthcaresystem.Patient.PatientService.bookAppointment(..))",
            throwing = "ex")
    public void logAppointmentBookingFailure(JoinPoint joinPoint, Exception ex) {
        Object[] args = joinPoint.getArgs();

        if (ex.getMessage().contains("Time slot already taken")) {
            log.warn("Double booking attempt prevented - Doctor ID: {}, Patient ID: {}, Date: {}, Time: {}, Reason: {}",
                    args[0], args[1], args[2], args[3], ex.getMessage());
        } else if (ex.getMessage().contains("Cannot book appointments in the past")) {
            log.warn("Past date booking rejected - Doctor ID: {}, Patient ID: {}, Date: {}, Time: {}, Reason: {}",
                    args[0], args[1], args[2], args[3], ex.getMessage());
        } else if (ex.getMessage().contains("already have an appointment")) {
            log.warn("Patient conflict detected - Doctor ID: {}, Patient ID: {}, Date: {}, Time: {}, Reason: {}",
                    args[0], args[1], args[2], args[3], ex.getMessage());
        } else {
            log.error("Appointment booking failed - Doctor ID: {}, Patient ID: {}, Date: {}, Time: {}, Error: {}",
                    args[0], args[1], args[2], args[3], ex.getMessage());
        }
    }

    // Log appointment cancellations
    @AfterReturning("execution(* com.example.healthcaresystem.Patient.PatientService.cancelAppointment(..))")
    public void logAppointmentCancellation(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        log.info("Appointment cancelled successfully - Appointment ID: {}, Patient ID: {}",
                args[0], args[1]);
    }

    // Log appointment cancellation failures
    @AfterThrowing(pointcut = "execution(* com.example.healthcaresystem.Patient.PatientService.cancelAppointment(..))",
            throwing = "ex")
    public void logAppointmentCancellationFailure(JoinPoint joinPoint, Exception ex) {
        Object[] args = joinPoint.getArgs();
        log.error("Appointment cancellation failed - Appointment ID: {}, Patient ID: {}, Error: {}",
                args[0], args[1], ex.getMessage());
    }

    // Log successful prescription creation
    @AfterReturning(pointcut = "execution(* com.example.healthcaresystem.Doctor.DoctorService.createPrescription(..))",
            returning = "prescription")
    public void logPrescriptionCreation(Prescription prescription) {
        log.info("Prescription created successfully - Prescription ID: {}, Patient ID: {}, Doctor ID: {}, Medications count: {}",
                prescription.getId(),
                prescription.getPatientId(),
                prescription.getDoctorId(),
                prescription.getMeds() != null ? prescription.getMeds().size() : 0);
    }

    // Log prescription creation attempts
    @Before("execution(* com.example.healthcaresystem.Doctor.DoctorService.createPrescription(..))")
    public void logPrescriptionCreationAttempt(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        log.info("Attempting to create prescription - Patient ID: {}, Doctor ID: {}",
                args[0], args[1]);
    }

    // Log prescription creation failures
    @AfterThrowing(pointcut = "execution(* com.example.healthcaresystem.Doctor.DoctorService.createPrescription(..))",
            throwing = "ex")
    public void logPrescriptionCreationFailure(JoinPoint joinPoint, Exception ex) {
        Object[] args = joinPoint.getArgs();
        log.error("Prescription creation failed - Patient ID: {}, Doctor ID: {}, Error: {}",
                args[0], args[1], ex.getMessage());
    }

    // Log prescription updates
    @AfterReturning(pointcut = "execution(* com.example.healthcaresystem.Doctor.DoctorService.updatePrescription(..))",
            returning = "prescription")
    public void logPrescriptionUpdate(Prescription prescription) {
        log.info("Prescription updated successfully - Prescription ID: {}, Status: {}, Medications count: {}",
                prescription.getId(),
                prescription.getStatus(),
                prescription.getMeds() != null ? prescription.getMeds().size() : 0);
    }

    // Log prescription status changes
    @AfterReturning("execution(* com.example.healthcaresystem.Doctor.DoctorService.completePrescription(..))")
    public void logPrescriptionCompletion(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        log.info("Prescription marked as completed - Prescription ID: {}", args[0]);
    }

    @AfterReturning("execution(* com.example.healthcaresystem.Doctor.DoctorService.cancelPrescription(..))")
    public void logPrescriptionCancellation(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        log.info("Prescription cancelled - Prescription ID: {}", args[0]);
    }
}