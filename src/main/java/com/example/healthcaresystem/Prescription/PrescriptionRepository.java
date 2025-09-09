package com.example.healthcaresystem.Prescription;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends MongoRepository<Prescription,String> {
    List<Prescription> findByDoctorId(Long doctorId);
    List<Prescription> findByPatientId(Long patientId);
    List<Prescription> findByStatus(String status);
    List<Prescription> findByPatientIdAndDoctorId(Long patientId, Long doctorId);
    List<Prescription> findByPatientIdAndStatus(Long patientId, String status);
}
