package ca.collegeuniversel.evenuc.repository;

import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.model.Inscription;
import ca.collegeuniversel.evenuc.model.Utilisateur;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InscriptionRepository extends JpaRepository<Inscription, Integer> {
    @EntityGraph(attributePaths = {"etudiant", "evenement"})
    List<Inscription> findByEtudiant(Utilisateur etudiant);

    @EntityGraph(attributePaths = {"etudiant", "evenement"})
    List<Inscription> findByEvenement(Evenement evenement);

    @Override
    @EntityGraph(attributePaths = {"etudiant", "evenement"})
    List<Inscription> findAll();

    @Override
    @EntityGraph(attributePaths = {"etudiant", "evenement"})
    Optional<Inscription> findById(Integer id);
}
