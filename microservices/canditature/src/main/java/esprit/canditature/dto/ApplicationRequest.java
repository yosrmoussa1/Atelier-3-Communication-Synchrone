package esprit.canditature.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Schema(description = "Données pour postuler à un job")
public record ApplicationRequest(
        @Schema(description = "Id du candidat (microservice CANDIDAT)", example = "1") @NotNull Long candidateId,
        @Schema(description = "Id du job (microservice JOB)", example = "1") @NotNull Long jobId,
        @Schema(description = "Lettre de motivation", example = "Très motivé par ce poste") @NotBlank String motivation,
        @Schema(description = "Date de candidature (facultative, date du jour par défaut)", example = "2026-11-30") LocalDate applicationDate) {}