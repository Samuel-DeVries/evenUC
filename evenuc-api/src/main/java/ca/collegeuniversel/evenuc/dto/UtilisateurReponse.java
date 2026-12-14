package ca.collegeuniversel.evenuc.dto;

import ca.collegeuniversel.evenuc.model.Role;
import ca.collegeuniversel.evenuc.model.Utilisateur;

import java.time.LocalDate;

public record UtilisateurReponse(Integer id, String courriel, String nom, Role role, LocalDate dateCreation) {
    public static UtilisateurReponse depuis(Utilisateur utilisateur) {
        return new UtilisateurReponse(utilisateur.getId(), utilisateur.getCourriel(), utilisateur.getNom(), utilisateur.getRole(), utilisateur.getDateCreation());
    }
}
