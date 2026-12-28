package my.example.demo.querytypes.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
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
                .setParameter("latestBirthDate", java.time.LocalDate.of(2008, 1, 15))
                .getResultList();
    }

    @Transactional(readOnly = true)
    public List<Visit> scenario12_entityManagerNativeQuery() {
        return entityManager.createNativeQuery("""
                select * from visits
                where starts_at >= :fromDate
                order by starts_at
                """, Visit.class)
                .setParameter("fromDate", LocalDateTime.of(2026, 1, 12, 10, 0))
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
                        builder.greaterThan(visit.get("startsAt"), LocalDateTime.of(2026, 1, 15, 10, 0))
                )
                .orderBy(builder.asc(visit.get("startsAt")));

        return entityManager.createQuery(criteria).getResultList();
    }

    // simple query with one condition
    @Transactional(readOnly = true)
    public List<Visit> scenario14_jpaCriteriaQuery2() {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Visit> criteria = builder.createQuery(Visit.class);
        Root<Visit> visit = criteria.from(Visit.class);

        criteria.select(visit).where(builder.like(visit.get("notes"), "%fever%"));

        return entityManager.createQuery(criteria).getResultList();
    }

    // the same query with named parameter
    @Transactional(readOnly = true)
    public List<Visit> scenario14_jpaCriteriaQuery3() {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Visit> criteria = builder.createQuery(Visit.class);
        ParameterExpression<String> p = builder.parameter(String.class, "myParam"); // parameter has name
        Root<Visit> visit = criteria.from(Visit.class);

        criteria.select(visit).where(builder.like(visit.get("notes"), p));

        return entityManager.createQuery(criteria).setParameter("myParam", "%fever%").getResultList();
    }

    // the same query with unnamed parameter
    @Transactional(readOnly = true)
    public List<Visit> scenario14_jpaCriteriaQuery4() {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Visit> criteria = builder.createQuery(Visit.class);
        ParameterExpression<String> p = builder.parameter(String.class);
        Root<Visit> visit = criteria.from(Visit.class);

        criteria.select(visit).where(builder.like(visit.get("notes"), p));

        TypedQuery<Visit> typedQuery = entityManager.createQuery(criteria);
        return typedQuery.setParameter(p, "%fever%").getResultList();
    }

}
