package ca.collegeuniversel.evenuc.repository;

import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.model.Utilisateur;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EvenementRepository extends JpaRepository<Evenement, Integer> {
    @EntityGraph(attributePaths = {"organisateur", "categorie"})
    List<Evenement> findByOrganisateur(Utilisateur organisateur);

    @Override
    @EntityGraph(attributePaths = {"organisateur", "categorie"})
    List<Evenement> findAll();

    @Override
    @EntityGraph(attributePaths = {"organisateur", "categorie"})
    Optional<Evenement> findById(Integer id);
}
