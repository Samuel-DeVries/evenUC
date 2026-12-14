package ca.collegeuniversel.evenuc.model;

/** Une catégorie d'événement (GET /api/categories). */
public class Categorie {

    private Integer id;
    private String nom;

    public Categorie(Integer id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public Integer getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    /** Le Spinner affiche le résultat de toString(). */
    @Override
    public String toString() {
        return nom;
    }
}
