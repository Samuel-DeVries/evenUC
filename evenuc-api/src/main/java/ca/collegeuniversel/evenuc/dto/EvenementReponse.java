package ca.collegeuniversel.evenuc.dto;

import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.model.StatutEvenement;

import java.time.LocalDateTime;

public record EvenementReponse(Integer id, String titre, String description, String lieu, LocalDateTime dateDebut, LocalDateTime dateFin, Short capacite, Integer placesRestantes, StatutEvenement statut, String organisateurNom, String categorieNom) {
    public static EvenementReponse depuis(Evenement evenement, Integer placesRestantes) {
        return new EvenementReponse(evenement.getId(), evenement.getTitre(), evenement.getDescription(), evenement.getLieu(), evenement.getDateDebut(), evenement.getDateFin(), evenement.getCapacite(), placesRestantes, evenement.getStatut(), evenement.getOrganisateur().getNom(), evenement.getCategorie() != null ? evenement.getCategorie().getNom() : null);
    }
}
