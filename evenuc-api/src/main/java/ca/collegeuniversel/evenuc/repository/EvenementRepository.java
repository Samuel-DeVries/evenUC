package ca.collegeuniversel.evenuc.repository;

import ca.collegeuniversel.evenuc.model.Categorie;
import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.model.StatutEvenement;
import ca.collegeuniversel.evenuc.model.Utilisateur;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EvenementRepository extends JpaRepository<Evenement, Integer> {
    @EntityGraph(attributePaths = {"organisateur", "categorie"})
    List<Evenement> findByCategorieAndStatutAndDateDebutAfter(Categorie categorie, StatutEvenement statut, LocalDateTime dateTime);

    @EntityGraph(attributePaths = {"organisateur", "categorie"})
    List<Evenement> findByStatutAndDateDebutAfter(StatutEvenement statut, LocalDateTime dateTime);

    @EntityGraph(attributePaths = {"organisateur", "categorie"})
    List<Evenement> findByTitreContainingIgnoreCaseAndStatutAndDateDebutAfter(String titre, StatutEvenement statut, LocalDateTime dateTime);

    @EntityGraph(attributePaths = {"organisateur", "categorie"})
    List<Evenement> findByCategorieAndTitreContainingIgnoreCaseAndStatutAndDateDebutAfter(Categorie categorie, String titre, StatutEvenement statut, LocalDateTime dateTime);

    @EntityGraph(attributePaths = {"organisateur", "categorie"})
    List<Evenement> findByOrganisateur(Utilisateur organisateur);

    @Override
    @EntityGraph(attributePaths = {"organisateur", "categorie"})
    List<Evenement> findAll();

    @Override
    @EntityGraph(attributePaths = {"organisateur", "categorie"})
    Optional<Evenement> findById(Integer id);
}
