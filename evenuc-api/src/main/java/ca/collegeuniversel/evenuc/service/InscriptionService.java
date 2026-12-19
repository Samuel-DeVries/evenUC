package ca.collegeuniversel.evenuc.service;

import ca.collegeuniversel.evenuc.dto.InscriptionReponse;
import ca.collegeuniversel.evenuc.model.*;
import ca.collegeuniversel.evenuc.repository.EvenementRepository;
import ca.collegeuniversel.evenuc.repository.InscriptionRepository;
import ca.collegeuniversel.evenuc.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InscriptionService {
    private final InscriptionRepository inscriptionRepository;
    private final EvenementRepository evenementRepository;
    private final UtilisateurRepository utilisateurRepository;

    public InscriptionService(InscriptionRepository inscriptionRepository, EvenementRepository evenementRepository, UtilisateurRepository utilisateurRepository) {
        this.inscriptionRepository = inscriptionRepository;
        this.evenementRepository = evenementRepository;
        this.utilisateurRepository = utilisateurRepository;
    }
     public List<InscriptionReponse> lister(Integer evenementId, String courrielOrganisateur) {
         Evenement evenement = trouverEvenement(evenementId);
         verifierProprietaire(evenement, courrielOrganisateur);
         return inscriptionRepository.findByEvenement(evenement).stream().map(InscriptionReponse::depuis).toList();
     }
     public List<InscriptionReponse> listerMesInscriptions(String courriel) {
        Utilisateur etudiant = trouverUtilisateur(courriel);
        verifierRoleEtudiant(etudiant);
        return inscriptionRepository.findByEtudiant(etudiant).stream().map(InscriptionReponse::depuis).toList();
     }
    public InscriptionReponse inscrire(Integer evenementId, String courrielEtudiant) {
        Utilisateur etudiant = trouverUtilisateur(courrielEtudiant);
        verifierRoleEtudiant(etudiant);
        Evenement evenement = trouverEvenement(evenementId);
        if (evenement.getStatut() != StatutEvenement.PUBLIE || evenement.getDateDebut().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de s'inscrire à un événement annulé, terminé ou déjà commencer");
        } else if (inscriptionRepository.existsByEtudiantAndEvenement(etudiant, evenement)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vous êtes déjà inscrit à cet événement");
        } else if (evenement.getCapacite() <= inscriptionRepository.countByEvenementAndStatutIn(evenement, List.of(StatutInscription.CONFIRMEE, StatutInscription.PRESENT))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "L'événement n'a plus de places disponibles");
        }
        Inscription inscription = new Inscription(etudiant, evenement);
        return InscriptionReponse.depuis(inscriptionRepository.save(inscription));
    }
    @Transactional
    public InscriptionReponse modifierStatut(Integer id, StatutInscription nouveauStatut, String courriel) {
        Inscription inscription = inscriptionRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inscription inexistante"));
        Evenement evenement = inscription.getEvenement();
        StatutInscription statutActuel = inscription.getStatut();
        LocalDateTime maintenant = LocalDateTime.now();

        if (nouveauStatut == StatutInscription.CONFIRMEE) {
            verifierProprietaire(evenement, courriel);
            if (statutActuel != StatutInscription.EN_ATTENTE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seule une inscription en attente peut être confirmée");
            } else if (evenement.getStatut() != StatutEvenement.PUBLIE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une inscription pour un événement non-publié ne peut être confirmée");
            } else if (evenement.getCapacite() <= inscriptionRepository.countByEvenementAndStatutIn(evenement, List.of(StatutInscription.CONFIRMEE, StatutInscription.PRESENT))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "L'événement est complet");
            }
        } else if (nouveauStatut == StatutInscription.REFUSEE) {
            verifierProprietaire(evenement, courriel);
            if (statutActuel != StatutInscription.EN_ATTENTE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seule une inscription en attente peut être refusée");
            }
        } else if (nouveauStatut == StatutInscription.PRESENT || nouveauStatut == StatutInscription.ABSENT) {
            if (statutActuel != StatutInscription.CONFIRMEE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seule une inscription confirmée peut être marquée comme présent ou absent");
            } else if (maintenant.isBefore(evenement.getDateDebut())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'événement doit être commencer pour marquer les présences");
            }
        } else if (nouveauStatut == StatutInscription.ANNULEE) {
            if (!inscription.getEtudiant().getCourriel().equals(courriel)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne pouvez qu'annuler vos propres inscriptions");
            } else if (statutActuel != StatutInscription.EN_ATTENTE && statutActuel != StatutInscription.CONFIRMEE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seule une inscription en attente ou confirmée peut être annulée");
            } else if (!maintenant.isBefore(evenement.getDateDebut())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'événement est déjà commencer");
            }
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transition de statut invalide");
        }
        inscription.setStatut(nouveauStatut);
        return InscriptionReponse.depuis(inscriptionRepository.save(inscription));
    }

    private Evenement trouverEvenement(Integer id) {
        return evenementRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Événement inexistant"));
    }
    private Utilisateur trouverUtilisateur(String courriel) {
        return utilisateurRepository.findByCourriel(courriel).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
    }
    private void  verifierProprietaire(Evenement evenement, String courriel) {
        if (!evenement.getOrganisateur().getCourriel().equals(courriel)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous n'êtes pas l'organisateur de cet événement");
        }
    }
    private void verifierRoleEtudiant(Utilisateur utilisateur) {
        if (!utilisateur.getRole().equals(Role.ETUDIANT)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seul les étudiants peuvent s'inscrire à des événements");
        }
    }
}
