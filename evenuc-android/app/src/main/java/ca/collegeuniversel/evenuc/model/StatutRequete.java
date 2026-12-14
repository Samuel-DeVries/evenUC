package ca.collegeuniversel.evenuc.model;

/** Corps de PATCH /api/inscriptions/{id}/statut : {"statut": "CONFIRMEE"}. */
public class StatutRequete {

    private final String statut;

    public StatutRequete(String statut) {
        this.statut = statut;
    }
}
