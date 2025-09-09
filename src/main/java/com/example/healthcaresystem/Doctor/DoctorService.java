package com.example.healthcaresystem.Doctor;

import com.example.healthcaresystem.MedicalRecord.MedicalRecord;
import com.example.healthcaresystem.MedicalRecord.MedicalRecordRepository;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRepository;
import com.example.healthcaresystem.Prescription.Prescription;
import com.example.healthcaresystem.Prescription.PrescriptionRepository;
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
                .orElse(new MedicalRecord(patientId));
    }




    public MedicalRecord addMedicalNote(Long patientId, Long doctorId, String noteContent) {
        if (noteContent == null || noteContent.trim().isEmpty()) {
            throw new IllegalArgumentException("Note content cannot be empty");
        }

        // Verify doctor and patient exist
        Doctor doctor = getDoctorById(doctorId);
        getPatientById(patientId);

        // Get or create medical record
        Optional<MedicalRecord> existingRecord = medicalRecordRepository.findByPatientId(patientId);
        MedicalRecord record;

        if (existingRecord.isPresent()) {
            record = existingRecord.get();
        } else {
            record = new MedicalRecord(patientId);
        }
        // Add note with doctor info and timestamp
        String noteKey = doctorId + "_" + doctor.getFirstName() + " " + doctor.getLastName() + "_" + LocalDateTime.now();
        record.getNotes().put(noteKey, noteContent);
        record.setUpdatedAt(LocalDateTime.now());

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
        Optional<MedicalRecord> existingRecord = medicalRecordRepository.findByPatientId(patientId);
        MedicalRecord record;

        if (existingRecord.isPresent()) {
            record = existingRecord.get();
        } else {
            record = new MedicalRecord(patientId);
        }

        // Add lab result with timestamp
        String resultKey = testType + "_" + LocalDateTime.now().toLocalDate();
        record.getLabResults().put(resultKey, result);
        record.setUpdatedAt(LocalDateTime.now());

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
        Optional<MedicalRecord> existingRecord = medicalRecordRepository.findByPatientId(patientId);
        MedicalRecord record;

        if (existingRecord.isPresent()) {
            record = existingRecord.get();
        } else {
            record = new MedicalRecord(patientId);
        }

        record.getPrescriptions().add(savedPrescription);
        record.setUpdatedAt(LocalDateTime.now());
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
