package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.RemoteResourceNotFoundException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository repository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }


    public Application create(ApplicationRequest req) {
        LocalDate date = req.applicationDate() != null
                ? req.applicationDate()
                : LocalDate.now();

        // Règle 5 : la date ne doit pas être dans le futur
        checkDateNotInFuture(date);

        // Règle 1 : vérifier que le candidat existe
        // Le RemoteErrorDecoder et le GlobalExceptionHandler
        // gèrent directement l'erreur 404.
        candidatClient.findById(req.candidateId());

        // Règle 2 : vérifier que le job existe
        JobDto job = jobClient.findById(req.jobId());

        // Fallback : JOB est indisponible
        if (job.id() == null) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service JOB est indisponible, réessayez plus tard"
            );
        }

        // Règle 3 : le job doit être disponible
        if (!job.available()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Le job " + req.jobId() + " n'est plus disponible"
            );
        }

        // Règle 4 : éviter les candidatures en double
        if (repository.existsByCandidateIdAndJobId(
                req.candidateId(), req.jobId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce candidat a déjà postulé à ce job"
            );
        }

        // Création de la candidature
        Application a = new Application();
        a.setCandidateId(req.candidateId());
        a.setJobId(req.jobId());
        a.setMotivation(req.motivation());
        a.setApplicationDate(date);

        return repository.save(a);
    }


    public List<Application> findAll(Long candidateId, Long jobId) {
        if (candidateId != null && jobId != null) return repository.findByCandidateIdAndJobId(candidateId, jobId);
        if (candidateId != null) return repository.findByCandidateId(candidateId);
        if (jobId != null) return repository.findByJobId(jobId);
        return repository.findAll();
    }

    public Application findById(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidature " + id + " introuvable"));
    }

    // 2 appels Feign : candidat + job
    // Si JOB est arrêté, le fallback renvoie un job dégradé ("JOB indisponible") au lieu d'une erreur
    public ApplicationDetails findDetails(Long id) {
        Application a = findById(id);
        Candidate candidate = candidatClient.findById(a.getCandidateId());
        JobDto job = jobClient.findById(a.getJobId());
        return new ApplicationDetails(a.getId(), a.getMotivation(), a.getApplicationDate(), candidate, job);
    }

    public Application update(Long id, ApplicationUpdate req) {
        Application a = findById(id);
        if (req.motivation() != null) {
            if (req.motivation().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La motivation ne peut pas être vide");
            }
            a.setMotivation(req.motivation());
        }
        if (req.applicationDate() != null) {
            checkDateNotInFuture(req.applicationDate());
            a.setApplicationDate(req.applicationDate());
        }
        return repository.save(a);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }

    private void checkDateNotInFuture(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La date de candidature ne peut pas être dans le futur");
        }
    }
}