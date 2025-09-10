package com.example.healthcaresystem.Doctor;

import com.example.healthcaresystem.Appointment.Appointment;
import com.example.healthcaresystem.Appointment.AppointmentRepository;
import com.example.healthcaresystem.MedicalRecord.MedicalRecord;
import com.example.healthcaresystem.MedicalRecord.MedicalRecordRepository;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRepository;
import com.example.healthcaresystem.Prescription.Prescription;
import com.example.healthcaresystem.Prescription.PrescriptionRepository;
import jakarta.transaction.Transactional;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;


import java.time.LocalTime;
import java.util.List;
import java.util.Objects;


@Service
@Data
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository ;
    private final MedicalRecordRepository medicalRecordRepository ;
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;

    @Autowired
    public DoctorService(DoctorRepository doctorRepository, PatientRepository patientRepository, MedicalRecordRepository medicalRecordRepository, PrescriptionRepository prescriptionRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Cacheable(value = "doctorsCache", key = "#doctorId")
    public Doctor getDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor not found with ID: " + doctorId));
    }

    @Cacheable(value = "patientsCache", key = "'allPatients'")
    public List<Patient> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();
        if (patients.isEmpty()) {
            throw new IllegalStateException("No patients found");
        }
        return patients;
    }

    @Cacheable(value = "patientsCache", key = "#patientId")
    public Patient getPatientById(Long patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient not found with ID: " + patientId));
    }

    @Cacheable(value = "medicalRecordsCache", key = "#patientId")
    public MedicalRecord getPatientMedicalRecord(Long patientId) {
        // First verify patient exists
        getPatientById(patientId);

        // Find existing medical record or create new one
        return medicalRecordRepository.findByPatientId(patientId)
                .orElseThrow(() -> new IllegalStateException("this patient's medical record is empty"));
    }

    @CacheEvict(value = "medicalRecordsCache", key = "#patientId")
    public MedicalRecord addMedicalNote(Long patientId, Long doctorId, String noteContent) {
        if (noteContent == null || noteContent.trim().isEmpty()) {
            throw new IllegalArgumentException("Note content cannot be empty");
        }

        // Verify doctor and patient exist
        getDoctorById(doctorId);
        getPatientById(patientId);

        // Get or create medical record
        MedicalRecord record = medicalRecordRepository.findByPatientId(patientId)
                .orElse(new MedicalRecord(patientId));

        // Use safe method from MedicalRecord
        record.addNote(doctorId, noteContent);

        return medicalRecordRepository.save(record);
    }

    // Updated Service Method - just add the missing doctorId parameter
    @CacheEvict(value = "medicalRecordsCache", key = "#patientId")
    public MedicalRecord addLabResult(Long patientId, Long doctorId, String testType, String result) {
        if (testType == null || testType.trim().isEmpty()) {
            throw new IllegalArgumentException("Test type cannot be empty");
        }
        if (result == null || result.trim().isEmpty()) {
            throw new IllegalArgumentException("Result cannot be empty");
        }

        // Verify patient exists
        getPatientById(patientId);

        // Get or create medical record
        MedicalRecord record = medicalRecordRepository.findByPatientId(patientId)
                .orElse(new MedicalRecord(patientId));

        // Use safe method from MedicalRecord
        record.addLabResult(testType, result);

        return medicalRecordRepository.save(record);
    }

    // Controller and LabResultRequest stay the same - they're already fine
    @CacheEvict(value = {"prescriptionsCache", "medicalRecordsCache"},
            key = "{'patient_' + #patientId + '_prescriptions', #patientId}")
    public Prescription createPrescription(Long patientId, Long doctorId, List<String> medications) {
        if (medications == null || medications.isEmpty()) {
            throw new IllegalArgumentException("Medications list cannot be empty");
        }

        // Verify doctor and patient exist
        getDoctorById(doctorId);
        getPatientById(patientId);

        // Create prescription
        Prescription prescription = new Prescription(medications, patientId, doctorId);
        Prescription savedPrescription = prescriptionRepository.save(prescription);

        // Add prescription to medical record
        MedicalRecord record = medicalRecordRepository.findByPatientId(patientId)
                .orElse(new MedicalRecord(patientId));

        // Use safe method from MedicalRecord
        record.addPrescription(savedPrescription);

        medicalRecordRepository.save(record);
        return savedPrescription;
    }

    @Cacheable(value = "prescriptionsCache", key = "'doctor_' + #doctorId + '_prescriptions'")
    public List<Prescription> getPrescriptionsByDoctor(Long doctorId) {
        // Verify doctor exists
        if(getDoctorById(doctorId)==null){
            throw new IllegalStateException("doctor not found");
        }

        if(prescriptionRepository.findByDoctorId(doctorId)==null){
            throw new IllegalStateException("no prescription found by this doctor yet");
        }
        return prescriptionRepository.findByDoctorId(doctorId);
    }

    @Cacheable(value = "prescriptionsCache", key = "'patient_' + #patientId + '_prescriptions'")
    public List<Prescription> getPrescriptionsByPatient(Long patientId) {
        // Verify patient exists
        if(getPatientById(patientId)==null){
            throw new IllegalStateException("no patient found with this id");
        }

        if(prescriptionRepository.findByPatientId(patientId)==null){
            throw new IllegalStateException("no prescription was found for this patient");
        }
        return prescriptionRepository.findByPatientId(patientId);
    }

    // UPDATED METHOD: Add authentication check
    @CachePut(value = "prescriptionsCache", key = "#prescriptionId")
    public Prescription updatePrescription(String prescriptionId, List<String> newMedications, Long authenticatedDoctorId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found with ID: " + prescriptionId));

        // Check if the authenticated doctor owns this prescription
        if (!Objects.equals(prescription.getDoctorId(), authenticatedDoctorId)) {
            throw new IllegalStateException("Access denied: You can only update your own prescriptions");
        }

        if (newMedications != null && !newMedications.isEmpty()) {
            prescription.setMeds(newMedications);
            return prescriptionRepository.save(prescription);
        }

        throw new IllegalArgumentException("New medications list cannot be empty");
    }

    // UPDATED METHOD: Add authentication check
    @CachePut(value = "prescriptionsCache", key = "#prescriptionId")
    public Prescription completePrescription(String prescriptionId, Long authenticatedDoctorId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found with ID: " + prescriptionId));

        // Check if the authenticated doctor owns this prescription
        if (!Objects.equals(prescription.getDoctorId(), authenticatedDoctorId)) {
            throw new IllegalStateException("Access denied: You can only complete your own prescriptions");
        }

        prescription.setStatus("COMPLETED");
        return prescriptionRepository.save(prescription);
    }

    // UPDATED METHOD: Add authentication check
    @CachePut(value = "prescriptionsCache", key = "#prescriptionId")
    public Prescription cancelPrescription(String prescriptionId, Long authenticatedDoctorId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found with ID: " + prescriptionId));

        // Check if the authenticated doctor owns this prescription
        if (!Objects.equals(prescription.getDoctorId(), authenticatedDoctorId)) {
            throw new IllegalStateException("Access denied: You can only cancel your own prescriptions");
        }

        prescription.setStatus("CANCELLED");
        return prescriptionRepository.save(prescription);
    }

    // UPDATED METHOD: Add authentication check
    @Cacheable(value = "prescriptionsCache", key = "#prescriptionId")
    public Prescription getPrescriptionById(String prescriptionId, Long authenticatedDoctorId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found with ID: " + prescriptionId));

        // Check if the authenticated doctor owns this prescription
        if (!Objects.equals(prescription.getDoctorId(), authenticatedDoctorId)) {
            throw new IllegalStateException("Access denied: You can only view your own prescriptions");
        }

        return prescription;
    }

    @Transactional
    @CacheEvict(value = "doctorsCache", key = "#doctorId")
    public Doctor addDoctorAvailability(Long doctorId, List<WeekDays> days,
                                        LocalTime startTime, LocalTime endTime,
                                        int intervalMinutes) {

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor not found with ID: " + doctorId));

        for (WeekDays day : days) {
            LocalTime time = startTime;

            while (!time.isAfter(endTime.minusMinutes(intervalMinutes))) {
                LocalTime currentTime = time; // effectively final for lambda

                // Check if slot already exists
                boolean exists = doctor.getTimeSlots().stream()
                        .anyMatch(slot -> slot.getDayOfWeek() == day && slot.getAvailableTime().equals(currentTime));

                if (!exists) {
                    doctor.getTimeSlots().add(new DoctorTimeSlot(day, currentTime));
                }

                time = time.plusMinutes(intervalMinutes);
            }
        }

        return doctorRepository.save(doctor);
    }

    @Cacheable(value = "appointmentsCache", key = "'doctor_' + #doctorId + '_appointments'")
    public List<Appointment> getDoctorAppointments(Long doctorId, Long authenticatedDoctorId) {
        // Ensure doctor can only access their own appointments
        if (!doctorId.equals(authenticatedDoctorId)) {
            throw new IllegalStateException("Access denied: You can only view your own appointments");
        }

        // Verify doctor exists
        getDoctorById(doctorId);

        List<Appointment> appointments = appointmentRepository.findByDoctorDoctorId(doctorId);
        if (appointments.isEmpty()) {
            throw new IllegalStateException("No appointments found for doctor ID: " + doctorId);
        }
        return appointments;
    }

    @Cacheable(value = "appointmentsCache", key = "'appointment_' + #appointmentId")
    public Appointment getDoctorAppointmentById(Long appointmentId, Long doctorId, Long authenticatedDoctorId) {
        // Ensure doctor can only access their own appointments
        if (!doctorId.equals(authenticatedDoctorId)) {
            throw new IllegalStateException("Access denied: You can only view your own appointments");
        }

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalStateException("Appointment not found with ID: " + appointmentId));

        // Verify this appointment belongs to the doctor
        if (!Objects.equals(appointment.getDoctor().getDoctorId(), doctorId)) {
            throw new IllegalStateException("This appointment does not belong to doctor ID: " + doctorId);
        }

        return appointment;
    }




    @CachePut(value = "appointmentsCache", key = "'appointment_' + #appointmentId")
    public Appointment completeAppointment(Long appointmentId, Long authenticatedDoctorId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalStateException("Appointment not found with ID: " + appointmentId));

        // Check if the authenticated doctor owns this appointment
        if (!Objects.equals(appointment.getDoctor().getDoctorId(), authenticatedDoctorId)) {
            throw new IllegalStateException("Access denied: You can only complete your own appointments");
        }

        appointment.setCompleted(true); // use your isCompleted field
        return appointmentRepository.save(appointment);
    }

}