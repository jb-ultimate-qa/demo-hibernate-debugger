package my.example.demo.querytypes.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import my.example.demo.querytypes.model.Doctor;
import my.example.demo.querytypes.model.Patient;
import my.example.demo.querytypes.model.Visit;
import my.example.demo.querytypes.model.VisitStatus;
import org.hibernate.Session;
import org.hibernate.StatelessSession;
import org.hibernate.query.MutationQuery;
import org.hibernate.query.NativeQuery;
import org.hibernate.query.SelectionQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HibernateQueryService {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<Doctor> scenario15_hibernateSelectionQuery() {
        Session session = entityManager.unwrap(Session.class);
        SelectionQuery<Doctor> query = session.createSelectionQuery("""
                from Doctor d
                where lower(d.lastName) like :pattern
                order by d.lastName
                """, Doctor.class);
        query.setParameter("pattern", "%o%");
        return query.getResultList();
    }

    @Transactional
    public int scenario16_hibernateMutationQuery() {
        Session session = entityManager.unwrap(Session.class);
        MutationQuery query = session.createMutationQuery("""
                update Visit v
                set v.notes = concat(coalesce(v.notes, ''), ' [reviewed]')
                where v.status = :status
                """);
        query.setParameter("status", VisitStatus.COMPLETED);
        return query.executeUpdate();
    }

    @Transactional(readOnly = true)
    public List<Visit> scenario17_hibernateNativeQuery() {
        Session session = entityManager.unwrap(Session.class);
        NativeQuery<Visit> query = session.createNativeQuery("""
                select v.*
                from visits v
                where v.starts_at < :before
                order by v.starts_at
                """, Visit.class);
        query.setParameter("before", LocalDateTime.of(2026, 1, 17, 10, 0));
        return query.getResultList();
    }

    @Transactional(readOnly = true)
    public List<Patient> scenario18_statelessSessionHqlQuery() {
        Session session = entityManager.unwrap(Session.class);
        try (StatelessSession statelessSession = session.getSessionFactory().openStatelessSession()) {
            return statelessSession.createSelectionQuery("""
                    from Patient p
                    where p.email like :domain
                    order by p.lastName
                    """, Patient.class)
                    .setParameter("domain", "%@example.com")
                    .getResultList();
        }
    }
}
