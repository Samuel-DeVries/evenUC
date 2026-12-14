package ca.collegeuniversel.evenuc.dto;

import ca.collegeuniversel.evenuc.model.Categorie;

public record CategorieReponse(Integer id, String nom) {
    public static CategorieReponse depuis(Categorie categorie) {
        return new CategorieReponse(categorie.getId(), categorie.getNom());
    }
}
