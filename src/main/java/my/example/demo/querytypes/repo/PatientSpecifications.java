package my.example.demo.querytypes.repo;

import my.example.demo.querytypes.model.Patient;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class PatientSpecifications {

    private PatientSpecifications() {
    }

    public static Specification<Patient> lastNameContains(String fragment) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("lastName")),
                        "%" + fragment.toLowerCase() + "%"
                );
    }

    public static Specification<Patient> bornBefore(LocalDate date) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThan(root.get("birthDate"), date);
    }
}
