package ca.collegeuniversel.evenuc.repository;

import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.model.Inscription;
import ca.collegeuniversel.evenuc.model.StatutInscription;
import ca.collegeuniversel.evenuc.model.Utilisateur;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InscriptionRepository extends JpaRepository<Inscription, Integer> {
    @EntityGraph(attributePaths = {"etudiant", "evenement", "evenement.organisateur", "evenement.categorie"})
    List<Inscription> findByEtudiant(Utilisateur etudiant);

    @EntityGraph(attributePaths = {"etudiant", "evenement"})
    List<Inscription> findByEvenement(Evenement evenement);

    boolean existsByEtudiantAndEvenement(Utilisateur etudiant, Evenement evenement);
    boolean existsByEvenement(Evenement evenement);

    Integer countByEvenementAndStatutIn(Evenement evenement, List<StatutInscription> statuts);

    @EntityGraph(attributePaths = {"etudiant", "evenement"})
    List<Inscription> findByEvenementAndStatutIn(Evenement evenement, List<StatutInscription> statuts);

    @Override
    @EntityGraph(attributePaths = {"etudiant", "evenement"})
    List<Inscription> findAll();

    @Override
    @EntityGraph(attributePaths = {"etudiant", "evenement", "evenement.organisateur"})
    Optional<Inscription> findById(Integer id);
}
