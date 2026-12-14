package ca.collegeuniversel.evenuc.model;

/** Corps de POST /api/auth/inscription : {nom, courriel, motDePasse, role}. */
public class CompteRequete {

    private final String nom;
    private final String courriel;
    private final String motDePasse;
    private final String role;

    public CompteRequete(String nom, String courriel, String motDePasse, String role) {
        this.nom = nom;
        this.courriel = courriel;
        this.motDePasse = motDePasse;
        this.role = role;
    }
}
