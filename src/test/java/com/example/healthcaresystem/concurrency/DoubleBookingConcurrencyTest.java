package com.example.healthcaresystem.concurrency;

import com.example.healthcaresystem.Appointment.AppointmentRepository;
import com.example.healthcaresystem.Doctor.Doctor;
import com.example.healthcaresystem.Doctor.DoctorRepository;
import com.example.healthcaresystem.Doctor.DoctorTimeSlot;
import com.example.healthcaresystem.Doctor.Speciality;
import com.example.healthcaresystem.Doctor.WeekDays;
import com.example.healthcaresystem.MedicalRecord.MedicalRecordRepository;
import com.example.healthcaresystem.Patient.Patient;
import com.example.healthcaresystem.Patient.PatientRepository;
import com.example.healthcaresystem.Patient.PatientService;
import com.example.healthcaresystem.Prescription.PrescriptionRepository;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fires 50 booking requests for the SAME doctor, date and time at the same instant,
 * against a real PostgreSQL database, and checks that exactly one of them wins.
 *
 * Each request runs in its own thread and its own transaction, like 50 real patients
 * pressing "Book" at once. A check-then-save without a database constraint lets
 * several of them through.
 */
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional(propagation = Propagation.NOT_SUPPORTED) // let each thread open its own transaction
class DoubleBookingConcurrencyTest {

    private static final int PATIENTS = 50;
    private static EmbeddedPostgres postgres;

    @SpringBootConfiguration
    @EntityScan(basePackages = "com.example.healthcaresystem")
    @EnableJpaRepositories(basePackageClasses = {
            AppointmentRepository.class, DoctorRepository.class, PatientRepository.class})
    @Import(PatientService.class)
    static class TestConfig {
    }

    // MongoDB is not part of booking, so its repositories are mocked.
    @MockitoBean
    MedicalRecordRepository medicalRecordRepository;
    @MockitoBean
    PrescriptionRepository prescriptionRepository;

    @Autowired
    PatientService patientService;
    @Autowired
    DoctorRepository doctorRepository;
    @Autowired
    PatientRepository patientRepository;
    @Autowired
    AppointmentRepository appointmentRepository;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) throws IOException {
        if (postgres == null) {
            postgres = EmbeddedPostgres.start();
        }
        registry.add("spring.datasource.url", () -> postgres.getJdbcUrl("postgres", "postgres"));
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "postgres");
    }

    @AfterAll
    static void stopDatabase() throws IOException {
        if (postgres != null) {
            postgres.close();
        }
    }

    @Test
    void fiftyPatientsBookingTheSameSlotAtOnce_onlyOneGetsIt() throws Exception {
        LocalDate date = LocalDate.now().plusDays(7);
        LocalTime time = LocalTime.of(10, 0);
        WeekDays day = WeekDays.valueOf(date.getDayOfWeek().name());

        Doctor doctor = new Doctor("Test", "Doctor", Speciality.GENERAL_MEDICINE);
        doctor.setTimeSlots(Set.of(new DoctorTimeSlot(day, time)));
        long doctorId = doctorRepository.save(doctor).getDoctorId();

        List<Long> patientIds = new ArrayList<>();
        for (int i = 0; i < PATIENTS; i++) {
            Patient p = patientRepository.save(
                    new Patient("Patient" + i, "Test", LocalDate.of(2000, 1, 1), "0590000000"));
            patientIds.add(p.getPatientId());
        }

        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        ConcurrentLinkedQueue<String> rejectionReasons = new ConcurrentLinkedQueue<>();
        CountDownLatch ready = new CountDownLatch(PATIENTS);
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(PATIENTS);

        for (Long patientId : patientIds) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    go.await(); // everyone starts at the same moment
                    patientService.bookAppointment(doctorId, patientId, date, time);
                    succeeded.incrementAndGet();
                } catch (Exception e) {
                    rejected.incrementAndGet();
                    rejectionReasons.add(e.getClass().getSimpleName());
                }
            });
        }

        ready.await();
        go.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(60, TimeUnit.SECONDS), "booking threads did not finish");

        int savedInDatabase = appointmentRepository
                .findByDoctorAndAppointmentDate(doctorRepository.findById(doctorId).orElseThrow(), date)
                .size();

        System.out.println("=== Double-booking test: " + PATIENTS + " parallel requests for one slot ===");
        System.out.println("Succeeded:            " + succeeded.get());
        System.out.println("Rejected:             " + rejected.get());
        System.out.println("Appointments in DB:   " + savedInDatabase);
        System.out.println("Rejection types:      " + new java.util.TreeSet<>(rejectionReasons));

        assertEquals(1, succeeded.get(), "exactly one booking should succeed");
        assertEquals(1, savedInDatabase, "exactly one appointment should be stored for the slot");
    }
}
