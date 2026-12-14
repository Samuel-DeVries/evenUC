package ca.collegeuniversel.evenuc.dto;

import ca.collegeuniversel.evenuc.model.Inscription;

public record InscriptionReponse(Integer id, String etudientnom, String evenementNom, String statut) {
    public static InscriptionReponse depuis(Inscription inscription) {
        return new InscriptionReponse(inscription.getId(), inscription.getEtudiant().getNom(), inscription.getEvenement().getTitre(), inscription.getStatut().name());
    }
}
