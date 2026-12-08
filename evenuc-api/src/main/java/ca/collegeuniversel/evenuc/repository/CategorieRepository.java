package ca.collegeuniversel.evenuc.repository;

import ca.collegeuniversel.evenuc.model.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategorieRepository extends JpaRepository<Categorie, Integer> {
    boolean existsByNom(String nom);
    Optional<Categorie> findByNom(String nom);
}
