package ca.collegeuniversel.evenuc.model;

/** Un utilisateur (GET /api/moi, et l'étudiant d'une inscription). Le mot de passe n'est jamais transmis. */
public class Utilisateur {

    private int id;
    private String nom;
    private String courriel;
    private String role;

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getCourriel() {
        return courriel;
    }

    public String getRole() {
        return role;
    }
}
