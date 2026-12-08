package ca.collegeuniversel.evenuc.repository;

import ca.collegeuniversel.evenuc.model.Evenement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvenementRepository extends JpaRepository<Evenement, Integer> {
}
