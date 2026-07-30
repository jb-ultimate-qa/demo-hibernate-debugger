package my.example.demo.querytypes.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import my.example.demo.querytypes.model.Doctor;
import my.example.demo.querytypes.model.Patient;
import my.example.demo.querytypes.model.Visit;
import my.example.demo.querytypes.model.VisitStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EntityManagerQueryService {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<Visit> scenario10_entityManagerJpqlPositionalParameter() {
        TypedQuery<Visit> query = entityManager.createQuery("""
                select v
                from Visit v
                where v.status = ?1
                order by v.startsAt
                """, Visit.class);
        query.setParameter(1, VisitStatus.SCHEDULED);
        return query.getResultList();
    }

    @Transactional(readOnly = true)
    public List<Patient> scenario11_entityManagerNamedQuery() {
        return entityManager.createNamedQuery("Patient.findAdultsNative", Patient.class)
                .setParameter("latestBirthDate", java.time.LocalDate.now().minusYears(18))
                .getResultList();
    }

    @Transactional(readOnly = true)
    public List<Visit> scenario12_entityManagerNativeQuery() {
        return entityManager.createNativeQuery("""
                select * from visits
                where starts_at >= :fromDate
                order by starts_at
                """, Visit.class)
                .setParameter("fromDate", LocalDateTime.now().minusDays(3))
                .getResultList();
    }

    @Transactional(readOnly = true)
    public List<Tuple> scenario13_entityManagerTupleProjection() {
        return entityManager.createQuery("""
                select d.specialization as specialization, count(v) as visitCount
                from Visit v
                join v.doctor d
                group by d.specialization
                order by count(v) desc
                """, Tuple.class)
                .getResultList();
    }

    @Transactional(readOnly = true)
    public List<Visit> scenario14_jpaCriteriaQuery() {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Visit> criteria = builder.createQuery(Visit.class);
        Root<Visit> visit = criteria.from(Visit.class);
        Join<Visit, Doctor> doctor = visit.join("doctor");

        criteria.select(visit)
                .where(
                        builder.equal(doctor.get("specialization"), "ENDOCRINOLOGY"),
                        builder.greaterThan(visit.get("startsAt"), LocalDateTime.now())
                )
                .orderBy(builder.asc(visit.get("startsAt")));

        return entityManager.createQuery(criteria).getResultList();
    }
}
