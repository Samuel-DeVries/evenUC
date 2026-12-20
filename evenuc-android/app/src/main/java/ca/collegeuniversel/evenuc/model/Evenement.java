package ca.collegeuniversel.evenuc.model;

/** Un événement tel que renvoyé par l'API (GET /api/evenements et GET /api/evenements/{id}). */
public class Evenement {

    public static final String PUBLIE = "PUBLIE";
    public static final String ANNULE = "ANNULE";
    public static final String TERMINE = "TERMINE";

    private int id;
    private String titre;
    private String description;
    private String lieu;
    private String dateDebut;       // ISO-8601, ex. 2026-12-18T13:00:00
    private String dateFin;
    private int capacite;
    private int placesRestantes;    // calculé par le serveur (R7)
    private String statut;
    // Mêmes noms que les clés JSON de l'API (EvenementReponse) : sinon Gson laisse null.
    private String categorieNom;     // nom de la catégorie
    private String organisateurNom;  // nom de l'organisateur

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getLieu() {
        return lieu;
    }

    public String getDateDebut() {
        return dateDebut;
    }

    public String getDateFin() {
        return dateFin;
    }

    public int getCapacite() {
        return capacite;
    }

    public int getPlacesRestantes() {
        return placesRestantes;
    }

    public String getStatut() {
        return statut;
    }

    public String getCategorie() {
        return categorieNom;
    }

    public String getOrganisateur() {
        return organisateurNom;
    }

    public boolean estPublie() {
        return PUBLIE.equals(statut);
    }

    public boolean estComplet() {
        return placesRestantes <= 0;
    }

    /** Places occupées (inscriptions confirmées ou présentes). */
    public int getPlacesOccupees() {
        return capacite - placesRestantes;
    }
}
