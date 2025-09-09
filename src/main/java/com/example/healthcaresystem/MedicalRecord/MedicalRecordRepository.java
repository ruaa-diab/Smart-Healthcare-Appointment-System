package com.example.healthcaresystem.MedicalRecord;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface MedicalRecordRepository extends MongoRepository<MedicalRecord,String> {
    Optional<MedicalRecord> findByPatientId(Long patientId);
}
