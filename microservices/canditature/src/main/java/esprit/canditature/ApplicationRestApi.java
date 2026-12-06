package esprit.canditature;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/mic3/candidature/applications")
@Tag(name = "Applications", description = "Candidatures des candidats aux offres d'emploi")
public class ApplicationRestApi {

    private final ApplicationService service;

    public ApplicationRestApi(ApplicationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les candidatures",
            description = "Les filtres candidateId et jobId sont facultatifs.")
    @ApiResponse(responseCode = "200", description = "Liste des candidatures")
    public List<Application> findAll(
            @Parameter(description = "Filtrer par candidat", example = "1") @RequestParam(required = false) Long candidateId,
            @Parameter(description = "Filtrer par job", example = "1") @RequestParam(required = false) Long jobId) {
        return service.findAll(candidateId, jobId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une candidature enrichie",
            description = "Renvoie la candidature avec le candidat et le job (2 appels Feign).")
    @ApiResponse(responseCode = "200", description = "Candidature trouvée")
    @ApiResponse(responseCode = "404", description = "Candidature introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "CANDIDAT ou JOB indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ApplicationDetails findById(@Parameter(description = "Id de la candidature", example = "1") @PathVariable Long id) {
        return service.findDetails(id);
    }

    @PostMapping
    @Operation(summary = "Postuler à un job",
            description = "Règles : candidat existant (404), job existant (404), job disponible (409), "
                    + "pas de doublon (409), date non future (400).")
    @ApiResponse(responseCode = "201", description = "Candidature créée")
    @ApiResponse(responseCode = "400", description = "Données invalides ou date dans le futur",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Candidat ou job introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Job fermé ou candidature déjà existante",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "Réponse d'un microservice illisible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "CANDIDAT ou JOB indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Application> create(@Valid @RequestBody ApplicationRequest request) {
        Application created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une candidature", description = "Modifie la motivation et/ou la date.")
    @ApiResponse(responseCode = "200", description = "Candidature modifiée")
    @ApiResponse(responseCode = "400", description = "Motivation vide ou date dans le futur",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Candidature introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public Application update(@Parameter(description = "Id de la candidature", example = "1") @PathVariable Long id,
                              @RequestBody ApplicationUpdate request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Retirer une candidature")
    @ApiResponse(responseCode = "204", description = "Candidature supprimée")
    @ApiResponse(responseCode = "404", description = "Candidature introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Id de la candidature", example = "1") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}