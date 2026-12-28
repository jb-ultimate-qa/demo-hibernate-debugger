package my.example.demo.querytypes.service;

import my.example.demo.querytypes.model.Doctor;
import my.example.demo.querytypes.model.Patient;
import my.example.demo.querytypes.model.Visit;
import my.example.demo.querytypes.model.VisitStatus;
import my.example.demo.querytypes.repo.DoctorRepository;
import my.example.demo.querytypes.repo.PatientRepository;
import my.example.demo.querytypes.repo.PatientSpecifications;
import my.example.demo.querytypes.repo.VisitRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RepositoryQueryService {

    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final VisitRepository visitRepository;

    public RepositoryQueryService(
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            VisitRepository visitRepository
    ) {
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.visitRepository = visitRepository;
    }

    @Transactional(readOnly = true)
    public List<Doctor> scenario0_derivedDoctorQuery_NoParams() {
        return doctorRepository.findByLastNameNotNull();
    }

    @Transactional(readOnly = true)
    public List<Doctor> scenario1_derivedDoctorQuery() {
        // one String parameter
        return doctorRepository.findBySpecializationOrderByLastName("DIAGNOSTICS");
    }

    @Transactional(readOnly = true)
    public List<Doctor> scenario1_derivedDoctorQuery_ListParameter() {
        // one List parameter
        List<Visit> byStatus = visitRepository.findByStatus(VisitStatus.SCHEDULED);
        return doctorRepository.findByVisitIn(byStatus);
    }

    @Transactional(readOnly = true)
    public List<Doctor> scenario1_derivedDoctorQuery_EmptyListParameter() {
        // one List parameter, but the list is empty
        List<Visit> byStatus = visitRepository.findByStatus(VisitStatus.CANCELLED);
        return doctorRepository.findByVisitIn(byStatus);
    }

    @Transactional(readOnly = true)
    public List<Visit> scenario2_derivedVisitQueryWithEnumAndRange() {
        return visitRepository.findByStatusAndStartsAtBetweenOrderByStartsAt(
                VisitStatus.SCHEDULED,
                LocalDateTime.of(2026, 1, 5, 10, 0),
                LocalDateTime.of(2026, 1, 25, 10, 0)
        );
    }

    @Transactional(readOnly = true)
    public List<Visit> scenario2_derivedVisitQueryWithEnum() {
        return visitRepository.findByStatus(
                VisitStatus.SCHEDULED
        );
    }

    @Transactional(readOnly = true)
    public List<Visit> scenario2_derivedVisitQueryWithDate() {
        return visitRepository.findByStartsAt(
                LocalDateTime.of(2026, 1, 5, 10, 0)
        );
    }

    @Transactional(readOnly = true)
    public List<Visit> scenario3_entityGraphQuery() {
        return visitRepository.findByPatientLastNameIgnoreCase("Johnson");
    }

    @Transactional(readOnly = true)
    public List<Visit> scenario4_repositoryJpqlQuery() {
        return visitRepository.findDetailedVisitsByDoctorSpecialization(
                "DIAGNOSTICS",
                LocalDateTime.of(2025, 12, 16, 10, 0)
        );
    }

    @Transactional(readOnly = true)
    public List<Visit> scenario5_repositoryNativeQuery() {
        return visitRepository.findUsingNativeSql("House");
    }

    @Transactional(readOnly = true)
    public List<Doctor> scenario6_repositoryNamedQuery() {
        return doctorRepository.findBySpecializationUsingNamedQuery("DERMATOLOGY");
    }

    @Transactional(readOnly = true)
    public List<Patient> scenario7_repositoryNamedNativeQuery() {
        return patientRepository.findAdultsUsingNamedNativeQuery(LocalDate.of(2008, 1, 15));
    }

    @Transactional(readOnly = true)
    public List<Patient> scenario8_specificationQuery() {
        return patientRepository.findAll(
                PatientSpecifications.lastNameContains("o")
                        .and(PatientSpecifications.bornBefore(LocalDate.of(2000, 1, 1))),
                Sort.by("lastName").ascending()
        );
    }

    // only one condition
    @Transactional(readOnly = true)
    public List<Patient> scenario8_specificationQuery1() {
        return patientRepository.findAll(
                PatientSpecifications.lastNameContains("o"),
                Sort.by("lastName").ascending()
        );
    }

    // only one condition
    @Transactional(readOnly = true)
    public List<Patient> scenario8_specificationQuery2() {
        return patientRepository.findAll(
                PatientSpecifications.bornBefore(LocalDate.of(2000, 1, 1)),
                Sort.by("lastName").ascending()
        );
    }

    @Transactional
    public int scenario9_repositoryBulkUpdateQuery() {
        return visitRepository.bulkUpdateStatus(
                VisitStatus.SCHEDULED,
                VisitStatus.CANCELLED,
                LocalDateTime.of(2026, 1, 15, 10, 0)
        );
    }
}
