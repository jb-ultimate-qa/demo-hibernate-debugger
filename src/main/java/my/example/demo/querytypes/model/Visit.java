package my.example.demo.querytypes.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "visits")
@NamedQuery(name = "Visit.General", query = "select v from Visit v")
public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(nullable = false)
    private LocalDateTime startsAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VisitStatus status;

    @Column(length = 1000)
    private String notes;

    protected Visit() {
    }

    public Visit(Doctor doctor, Patient patient, LocalDateTime startsAt, VisitStatus status, String notes) {
        this.doctor = doctor;
        this.patient = patient;
        this.startsAt = startsAt;
        this.status = status;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public Patient getPatient() {
        return patient;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public VisitStatus getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    @Override
    public String toString() {
        return "Visit{" +
                "id=" + id +
                ", doctorId=" + doctor.getId() +
                ", patientId=" + patient.getId() +
                ", startsAt=" + startsAt +
                ", status=" + status +
                ", notes='" + notes + '\'' +
                '}';
    }
}
