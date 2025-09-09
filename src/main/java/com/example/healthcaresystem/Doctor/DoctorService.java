package com.example.healthcaresystem.Doctor;

import ch.qos.logback.classic.spi.IThrowableProxy;
import com.example.healthcaresystem.MedicalRecord.MedicalRecord;
import com.example.healthcaresystem.MedicalRecord.MedicalRecordRepository;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRepository;
import com.example.healthcaresystem.Prescription.Prescription;
import com.example.healthcaresystem.Prescription.PrescriptionRepository;
import com.mongodb.internal.connection.tlschannel.NeedsWriteException;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Data
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository ;
    private final MedicalRecordRepository medicalRecordRepository ;
    private final PrescriptionRepository prescriptionRepository;



    @Autowired
    public DoctorService(DoctorRepository doctorRepository, PatientRepository patientRepository, MedicalRecordRepository medicalRecordRepository, PrescriptionRepository prescriptionRepository) {
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.prescriptionRepository = prescriptionRepository;
    }


    public Doctor getDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalStateException("Doctor not found with ID: " + doctorId));
    }


    public List<Patient> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();
        if (patients.isEmpty()) {
            throw new IllegalStateException("No patients found");
        }
        return patients;
    }


    public Patient getPatientById(Long patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalStateException("Patient not found with ID: " + patientId));
    }
    public MedicalRecord getPatientMedicalRecord(Long patientId) {
        // First verify patient exists
        getPatientById(patientId);

        // Find existing medical record or create new one
        return medicalRecordRepository.findByPatientId(patientId)
                .orElseThrow(() -> new IllegalStateException("this patient's medical record is empty"));
    }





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

    public MedicalRecord addLabResult(Long patientId, String testType, String result) {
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


    // Get all prescriptions by doctor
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

    public Prescription updatePrescription(String prescriptionId, List<String> newMedications) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found with ID: " + prescriptionId));

        if (newMedications != null && !newMedications.isEmpty()) {
            prescription.setMeds(newMedications);
            return prescriptionRepository.save(prescription);
        }

        throw new IllegalArgumentException("New medications list cannot be empty");
    }

    // Mark prescription as completed
    public Prescription completePrescription(String prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found with ID: " + prescriptionId));

        prescription.setStatus("COMPLETED");
        return prescriptionRepository.save(prescription);
    }

    // Cancel prescription
    public Prescription cancelPrescription(String prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found with ID: " + prescriptionId));

        prescription.setStatus("CANCELLED");
        return prescriptionRepository.save(prescription);
    }

    // Get prescription by ID
    public Prescription getPrescriptionById(String prescriptionId) {
        return prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new IllegalStateException("Prescription not found with ID: " + prescriptionId));
    }




}
