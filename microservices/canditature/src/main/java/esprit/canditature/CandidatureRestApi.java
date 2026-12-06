package esprit.canditature;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.JobDto;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mic3/candidature")
@Tag(name = "Démo Feign", description = "Appels directs vers CANDIDAT et JOB (démonstration)")
public class CandidatureRestApi {

    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    // Injection par constructeur : Spring fournit les proxys générés par @EnableFeignClients
    public CandidatureRestApi(CandidatClient candidatClient, JobClient jobClient) {
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @GetMapping("/hello")
    @Operation(summary = "Test de disponibilité du microservice")
    @ApiResponse(responseCode = "200", description = "Le microservice répond")
    public String sayHello() {
        return "Hello Im microservice 3!";
    }

    /**
     * GET http://localhost:8085/mic3/candidature/candidat/1
     * candidature -> (Eureka : où est CANDIDAT ?) -> GET http://<instance>/mic1/candidates/1
     */
    @GetMapping("/candidat/{id}")
    @Operation(summary = "Récupérer un candidat via CANDIDAT (Feign)",
            description = "Appelle le microservice CANDIDAT par son nom Eureka, sans URL ni port en dur.")
    @ApiResponse(responseCode = "200", description = "Candidat trouvé")
    @ApiResponse(responseCode = "404", description = "Candidat introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Réponse de CANDIDAT illisible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "CANDIDAT indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public Candidate getCandidat(
            @Parameter(description = "Id du candidat", example = "1") @PathVariable("id") Long id) {
        return candidatClient.findById(id);
    }

    /**
     * GET http://localhost:8085/mic3/candidature/job/1
     * candidature -> (Eureka : où est JOB ?) -> GET http://<instance>/mic2/jobs/1
     */
    @GetMapping("/job/{id}")
    @Operation(summary = "Récupérer un job via JOB (Feign)",
            description = "Appelle le microservice JOB par son nom Eureka, sans URL ni port en dur.")
    @ApiResponse(responseCode = "200", description = "Job trouvé")
    @ApiResponse(responseCode = "404", description = "Job introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Réponse de JOB illisible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "JOB indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public JobDto getJob(
            @Parameter(description = "Id du job", example = "1") @PathVariable("id") Long id) {
        return jobClient.findById(id);
    }
}