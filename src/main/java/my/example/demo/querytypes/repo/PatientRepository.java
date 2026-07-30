package my.example.demo.querytypes.repo;

import my.example.demo.querytypes.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long>, JpaSpecificationExecutor<Patient> {

    Optional<Patient> findFirstByEmailIgnoreCase(String email);

    @Query(name = "Patient.findAdultsNative", nativeQuery = true)
    List<Patient> findAdultsUsingNamedNativeQuery(@Param("latestBirthDate") LocalDate latestBirthDate);
}
