package ca.collegeuniversel.evenuc.dto;

import ca.collegeuniversel.evenuc.model.Inscription;

import java.time.LocalDateTime;

public record InscriptionReponse(Integer id, Integer evenementId, String evenementNom, LocalDateTime dateDebut, String etudiantNom, String statut, LocalDateTime dateDemande) {
    public static InscriptionReponse depuis(Inscription inscription) {
        return new InscriptionReponse(inscription.getId(), inscription.getEvenement().getId(), inscription.getEvenement().getTitre(), inscription.getEvenement().getDateDebut(), inscription.getEtudiant().getNom(), inscription.getStatut().name(), inscription.getDateDemande());
    }
}
