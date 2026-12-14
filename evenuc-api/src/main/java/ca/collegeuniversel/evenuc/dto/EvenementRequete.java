package ca.collegeuniversel.evenuc.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record EvenementRequete(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 100, message = "Le titre ne peut pas dépasser 100 caractères")
        String titre,

        String description,

        @Size(max = 100, message = "Le lieu ne peut pas dépasser 100 caractères")
        String lieu,

        @NotBlank(message = "La date de début est obligatoire")
        @FutureOrPresent(message = "La date de début ne doit pas être passée")
        LocalDateTime dateDebut,

        @NotBlank(message = "La date de fin est obligatoire")
        @Future(message = "La date de fin doit être dans le futur")
        LocalDateTime dateFin,

        @NotBlank(message = "La capacité est obligatoire")
        @Positive(message = "La capacité doit être suppérieur à 0")
        Short capacite,

        Integer categorieId
) {
}
