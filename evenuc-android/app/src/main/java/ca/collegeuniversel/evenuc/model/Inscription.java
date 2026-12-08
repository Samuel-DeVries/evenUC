package ca.collegeuniversel.evenuc.model;

import ca.collegeuniversel.evenuc.util.Formats;

/**
 * Une inscription d'un étudiant à un événement.
 * - GET /api/moi/inscriptions : « evenement » est rempli.
 * - GET /api/evenements/{id}/inscriptions : « etudiant » est rempli.
 */
public class Inscription {

    public static final String EN_ATTENTE = "EN_ATTENTE";
    public static final String CONFIRMEE = "CONFIRMEE";
    public static final String REFUSEE = "REFUSEE";
    public static final String ANNULEE = "ANNULEE";
    public static final String PRESENT = "PRESENT";
    public static final String ABSENT = "ABSENT";

    private int id;
    private String statut;
    private String dateDemande;
    private Evenement evenement;
    private Utilisateur etudiant;

    public int getId() {
        return id;
    }

    public String getStatut() {
        return statut;
    }

    public String getDateDemande() {
        return dateDemande;
    }

    public Evenement getEvenement() {
        return evenement;
    }

    public Utilisateur getEtudiant() {
        return etudiant;
    }

    /** L'étudiant peut annuler une demande en attente ou confirmée tant que l'événement n'a pas commencé. */
    public boolean peutEtreAnnulee() {
        boolean statutOk = EN_ATTENTE.equals(statut) || CONFIRMEE.equals(statut);
        return statutOk && evenement != null && !Formats.estCommence(evenement.getDateDebut());
    }
}
