package ca.collegeuniversel.evenuc.model;

/** Corps de POST /api/auth/connexion. */
public class ConnexionRequete {

    private final String courriel;
    private final String motDePasse;

    public ConnexionRequete(String courriel, String motDePasse) {
        this.courriel = courriel;
        this.motDePasse = motDePasse;
    }
}
