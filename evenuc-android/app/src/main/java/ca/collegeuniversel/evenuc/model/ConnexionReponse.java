package ca.collegeuniversel.evenuc.model;

/** Réponse de POST /api/auth/connexion : {token, type, nom, role}. */
public class ConnexionReponse {

    private String token;
    private String type;
    private String nom;
    private String role;

    public String getToken() {
        return token;
    }

    public String getType() {
        return type;
    }

    public String getNom() {
        return nom;
    }

    public String getRole() {
        return role;
    }
}
