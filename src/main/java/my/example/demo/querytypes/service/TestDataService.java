package my.example.demo.querytypes.service;

import my.example.demo.querytypes.model.Doctor;
import my.example.demo.querytypes.model.Patient;
import my.example.demo.querytypes.model.Visit;
import my.example.demo.querytypes.model.VisitStatus;
import my.example.demo.querytypes.repo.DoctorRepository;
import my.example.demo.querytypes.repo.PatientRepository;
import my.example.demo.querytypes.repo.VisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class TestDataService {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final VisitRepository visitRepository;

    public TestDataService(
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            VisitRepository visitRepository
    ) {
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.visitRepository = visitRepository;
    }

    @Transactional
    public void createTestData() {
        Doctor house = doctorRepository.save(new Doctor("Gregory", "House", "DIAGNOSTICS"));
        Doctor wilson = doctorRepository.save(new Doctor("James", "Wilson", "DERMATOLOGY"));
        Doctor cuddy = doctorRepository.save(new Doctor("Lisa", "Cuddy", "ENDOCRINOLOGY"));

        Patient alice = patientRepository.save(new Patient(
                "Alice", "Brown", "alice@example.com", LocalDate.of(1988, 4, 12)
        ));
        Patient bob = patientRepository.save(new Patient(
                "Bob", "Smith", "bob@example.com", LocalDate.of(2002, 9, 3)
        ));
        Patient clara = patientRepository.save(new Patient(
                "Clara", "Johnson", "clara@example.com", LocalDate.of(1975, 1, 20)
        ));

        visitRepository.save(new Visit(
                house, alice, LocalDateTime.of(2026, 1, 11, 10, 0),
                VisitStatus.SCHEDULED, "Recurring fever"
        ));
        visitRepository.save(new Visit(
                wilson, clara, LocalDateTime.of(2026, 1, 13, 10, 0),
                VisitStatus.COMPLETED, "Routine skin check"
        ));
        visitRepository.save(new Visit(
                cuddy, bob, LocalDateTime.of(2026, 1, 16, 10, 0),
                VisitStatus.SCHEDULED, "Hormone panel review"
        ));
        visitRepository.save(new Visit(
                house, clara, LocalDateTime.of(2026, 1, 18, 10, 0),
                VisitStatus.SCHEDULED, "Unexplained fatigue"
        ));
    }
}
