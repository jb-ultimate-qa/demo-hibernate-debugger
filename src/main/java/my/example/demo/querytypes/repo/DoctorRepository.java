package my.example.demo.querytypes.repo;

import my.example.demo.querytypes.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    List<Doctor> findBySpecializationOrderByLastName(String specialization);

    @Query(name = "Doctor.findBySpecializationNamed")
    List<Doctor> findBySpecializationUsingNamedQuery(@Param("specialization") String specialization);
}
