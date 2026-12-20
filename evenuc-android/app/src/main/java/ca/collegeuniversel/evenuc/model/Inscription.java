package ca.collegeuniversel.evenuc.model;

import ca.collegeuniversel.evenuc.util.Formats;

/**
 * Une inscription d'un étudiant à un événement, telle que renvoyée par l'API (InscriptionReponse).
 * Les champs sont « à plat » : l'API envoie le nom de l'événement et le nom de l'étudiant,
 * pas des objets complets. Les noms des attributs doivent être identiques aux clés JSON.
 */
public class Inscription {

    public static final String EN_ATTENTE = "EN_ATTENTE";
    public static final String CONFIRMEE = "CONFIRMEE";
    public static final String REFUSEE = "REFUSEE";
    public static final String ANNULEE = "ANNULEE";
    public static final String PRESENT = "PRESENT";
    public static final String ABSENT = "ABSENT";

    private int id;
    private int evenementId;        // sert à ouvrir le détail de l'événement
    private String evenementNom;    // titre de l'événement
    private String dateDebut;       // ISO-8601, début de l'événement
    private String etudiantNom;     // nom de l'étudiant inscrit
    private String statut;
    private String dateDemande;

    public int getId() {
        return id;
    }

    public int getEvenementId() {
        return evenementId;
    }

    public String getEvenementNom() {
        return evenementNom;
    }

    public String getDateDebut() {
        return dateDebut;
    }

    public String getEtudiantNom() {
        return etudiantNom;
    }

    public String getStatut() {
        return statut;
    }

    public String getDateDemande() {
        return dateDemande;
    }

    /** L'étudiant peut annuler une demande en attente ou confirmée tant que l'événement n'a pas commencé. */
    public boolean peutEtreAnnulee() {
        boolean statutOk = EN_ATTENTE.equals(statut) || CONFIRMEE.equals(statut);
        return statutOk && dateDebut != null && !Formats.estCommence(dateDebut);
    }
}
