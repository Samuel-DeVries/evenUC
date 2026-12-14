package ca.collegeuniversel.evenuc.model;

/** Corps de POST /api/evenements et PUT /api/evenements/{id} (formulaire de l'organisateur). */
public class EvenementRequete {

    private final String titre;
    private final String description;
    private final String lieu;
    private final Integer categorieId;
    private final String dateDebut;     // ISO-8601, ex. 2026-12-18T13:00:00
    private final String dateFin;
    private final int capacite;

    public EvenementRequete(String titre, String description, String lieu, Integer categorieId,
                            String dateDebut, String dateFin, int capacite) {
        this.titre = titre;
        this.description = description;
        this.lieu = lieu;
        this.categorieId = categorieId;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.capacite = capacite;
    }
}
