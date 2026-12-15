package ca.collegeuniversel.evenuc.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConnexionRequete(
        @NotBlank(message = "Le courriel est obligatoire")
        @Email(message = "Le courriel est invalide")
        String courriel,

        @NotBlank(message = "Le mot de passe est obligatoire")
        String motDePasse
) {
}
