package my.example.demo.querytypes.repo;

import my.example.demo.querytypes.model.Visit;
import my.example.demo.querytypes.model.VisitStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface VisitRepository extends JpaRepository<Visit, Long> {


    List<Visit> findByStatus(VisitStatus visitStatus);

    List<Visit> findByStartsAt(LocalDateTime localDateTime);

    List<Visit> findByStatusAndStartsAtBetweenOrderByStartsAt(VisitStatus status, LocalDateTime from, LocalDateTime to);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Visit> findByPatientLastNameIgnoreCase(String patientLastName);

    @Query("""
            select v
            from Visit v
            join fetch v.doctor d
            join fetch v.patient p
            where d.specialization = :specialization_named
              and v.startsAt >= :from_named
            order by v.startsAt
            """)
    List<Visit> findDetailedVisitsByDoctorSpecialization(
            @Param("specialization_named") String specialization,
            @Param("from_named") LocalDateTime from
    );

    @Query(value = """
            select v.*
            from visits v
            join doctors d on d.id = v.doctor_id
            where d.last_name = :doctorLastName
            order by v.starts_at
            """, nativeQuery = true)
    List<Visit> findUsingNativeSql(@Param("doctorLastName") String doctorLastName);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Visit v
            set v.status = :newStatus
            where v.status = :oldStatus
              and v.startsAt < :before
            """)
    int bulkUpdateStatus(
            @Param("oldStatus") VisitStatus oldStatus,
            @Param("newStatus") VisitStatus newStatus,
            @Param("before") LocalDateTime before
    );
}
