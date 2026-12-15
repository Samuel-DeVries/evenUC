package ca.collegeuniversel.evenuc.dto;

import ca.collegeuniversel.evenuc.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreationRequete(
        @NotBlank(message = "Le courriel est obligatoire")
        @Email(message = "Le courriel est invalide")
        String courriel,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 72, message = "Le mot de passe doit être au minimum 8 caractères et au maximum 72 caractères")
        String MotDePasse,

        @NotBlank(message = "Le nom est obligatoire")
        String nom,

        @NotNull(message = "Le rôle est obligatoire")
        Role role
) {
}
