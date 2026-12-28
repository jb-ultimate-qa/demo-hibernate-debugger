package my.example.demo.querytypes.repo;

import my.example.demo.querytypes.model.Doctor;
import my.example.demo.querytypes.model.Visit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    List<Doctor> findByLastNameNotNull();

    List<Doctor> findBySpecializationOrderByLastName(String specialization);

    @Query(name = "Doctor.findBySpecializationNamed")
    List<Doctor> findBySpecializationUsingNamedQuery(@Param("specialization_named") String specialization);

    @Query("""
        select distinct d from Doctor d
        join d.visits v
        where v in :visits
        """)
    List<Doctor> findByVisitIn(@Param("visits") List<Visit> visits);
}
