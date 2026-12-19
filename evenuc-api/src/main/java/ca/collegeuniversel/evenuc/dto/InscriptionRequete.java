package ca.collegeuniversel.evenuc.dto;

import ca.collegeuniversel.evenuc.model.StatutInscription;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InscriptionRequete(@NotNull(message = "Le statut est obligatoire") StatutInscription statut) {
}
