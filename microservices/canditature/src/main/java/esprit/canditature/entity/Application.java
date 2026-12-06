package esprit.canditature.entity;


import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "application",
        uniqueConstraints = @UniqueConstraint(columnNames = {"candidateId", "jobId"}))
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long candidateId;   // id d'un candidat du microservice CANDIDAT

    @Column(nullable = false)
    private Long jobId;         // id d'un job du microservice JOB

    @Column(nullable = false)
    private String motivation;

    private LocalDate applicationDate;

    public Long getId() { return id; }
    public Long getCandidateId() { return candidateId; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }
    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }
    public String getMotivation() { return motivation; }
    public void setMotivation(String motivation) { this.motivation = motivation; }
    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }
}
