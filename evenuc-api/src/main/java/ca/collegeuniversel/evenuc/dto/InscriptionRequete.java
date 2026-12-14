package ca.collegeuniversel.evenuc.dto;

import ca.collegeuniversel.evenuc.model.StatutInscription;
import jakarta.validation.constraints.NotBlank;

public record InscriptionRequete(@NotBlank(message = "Le statut est obligatoire") StatutInscription statut) {
}
