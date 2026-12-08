package ca.collegeuniversel.evenuc.repository;

import ca.collegeuniversel.evenuc.model.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscriptionRepository extends JpaRepository<Inscription, Integer> {
}
