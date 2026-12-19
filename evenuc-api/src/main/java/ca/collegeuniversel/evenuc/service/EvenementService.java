package ca.collegeuniversel.evenuc.service;

import ca.collegeuniversel.evenuc.dto.EvenementReponse;
import ca.collegeuniversel.evenuc.dto.EvenementRequete;
import ca.collegeuniversel.evenuc.model.*;
import ca.collegeuniversel.evenuc.repository.CategorieRepository;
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
public class EvenementService {
    private final List<StatutInscription> STATUTS_OCCUPANT_PLACE = List.of(StatutInscription.CONFIRMEE, StatutInscription.PRESENT);
    private final List<StatutInscription> STATUTS_ACTIFS = List.of(StatutInscription.EN_ATTENTE, StatutInscription.CONFIRMEE);

    private final EvenementRepository evenementRepository;
    private final CategorieRepository categorieRepository;
    private final InscriptionRepository inscriptionRepository;
    private final UtilisateurRepository utilisateurRepository;

    public EvenementService(EvenementRepository evenementRepository, CategorieRepository categorieRepository, InscriptionRepository inscriptionRepository, UtilisateurRepository utilisateurRepository) {
        this.evenementRepository = evenementRepository;
        this.categorieRepository = categorieRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public List<EvenementReponse> lister(Integer categorieId, String recherche) {
        LocalDateTime maintenant = LocalDateTime.now();
        String terme = (recherche != null && !recherche.isBlank()) ? recherche.trim() : null;
        List<Evenement> evenements;
        if (categorieId == null && terme == null) {
            evenements = evenementRepository.findByStatutAndDateDebutAfter(StatutEvenement.PUBLIE, maintenant);
        } else if (categorieId != null) {
            Categorie categorie = categorieRepository.findById(categorieId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie inexistante"));
            if (terme == null) {
                evenements = evenementRepository.findByCategorieAndStatutAndDateDebutAfter(categorie, StatutEvenement.PUBLIE, maintenant);
            }else {
                evenements = evenementRepository.findByCategorieAndTitreContainingIgnoreCaseAndStatutAndDateDebutAfter(categorie, terme, StatutEvenement.PUBLIE, maintenant);
            }
        } else {
            evenements = evenementRepository.findByTitreContainingIgnoreCaseAndStatutAndDateDebutAfter(terme, StatutEvenement.PUBLIE, maintenant);
        }
        return evenements.stream().map(this::versReponse).toList();
    }

    public EvenementReponse details(Integer id) {
        Evenement evenement = trouverEvenement(id);
        return versReponse(evenement);
    }
    public List<EvenementReponse> listerParOrganisateur(String courrielOrganisateur) {
        Utilisateur organisateur = trouverUtilisateur(courrielOrganisateur);
        return evenementRepository.findByOrganisateur(organisateur).stream().map(this::versReponse).toList();
    }
    public EvenementReponse creer(EvenementRequete requete, String courriel) {
        Utilisateur organisateur = trouverUtilisateur(courriel);
        String titre = requete.titre().trim();
        String description = requete.description() != null ? requete.description().trim() : null;
        String lieu = requete.lieu() != null ? requete.lieu().trim() : null;
        LocalDateTime dateDebut = requete.dateDebut();
        LocalDateTime dateFin = requete.dateFin();
        Short capacite = requete.capacite();
        Categorie categorie = (requete.categorieId() != null) ? categorieRepository.findById(requete.categorieId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie inexistante")) : null;
        validerDates(dateDebut, dateFin);
        Evenement evenement = new Evenement(titre, description, lieu, dateDebut, dateFin, capacite, organisateur, categorie);
        return versReponse(evenementRepository.save(evenement));
    }
    @Transactional
    public EvenementReponse modifier(Integer evenementId, EvenementRequete requete, String courrielOrganisateur) {
        Evenement evenement = trouverEvenement(evenementId);
        verifierProprietaire(evenement, courrielOrganisateur);
        if (evenement.getStatut() != StatutEvenement.PUBLIE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Impossible de modifier un événement annulé ou terminé");
        }
        String titre = requete.titre().trim();
        String description = requete.description() != null ? requete.description().trim() : null;
        String lieu = requete.lieu() != null ? requete.lieu().trim() : null;
        LocalDateTime dateDebut = requete.dateDebut();
        LocalDateTime dateFin = requete.dateFin();
        Short capacite = requete.capacite();
        Categorie categorie = (requete.categorieId() != null) ? categorieRepository.findById(requete.categorieId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie inexistante")) : null;
        validerDates(dateDebut, dateFin);
        if (capacite < inscriptionRepository.countByEvenementAndStatutIn(evenement, STATUTS_OCCUPANT_PLACE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La capacité ne peut pas être inférieur au nombre de places déjà réservées");
        }
        evenement.setTitre(titre);
        evenement.setDescription(description);
        evenement.setLieu(lieu);
        evenement.setDateDebut(dateDebut);
        evenement.setDateFin(dateFin);
        evenement.setCapacite(capacite);
        evenement.setCategorie(categorie);
        return versReponse(evenementRepository.save(evenement));
}
@Transactional
public EvenementReponse annuler(Integer evenementId, String courrielOrganisateur) {
    Evenement evenement =trouverEvenement(evenementId);
    verifierProprietaire(evenement, courrielOrganisateur);
    if (evenement.getStatut() == StatutEvenement.ANNULE) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cette événement est déjà annulé");
    }
    evenement.setStatut(StatutEvenement.ANNULE);
    List<Inscription> inscriptionsActives = inscriptionRepository.findByEvenementAndStatutIn(evenement, STATUTS_ACTIFS);
    inscriptionsActives.forEach(inscription -> inscription.setStatut(StatutInscription.ANNULEE));
    inscriptionRepository.saveAll(inscriptionsActives);
    return versReponse(evenementRepository.save(evenement));
}
    public void  supprimer(Integer evenementId, String courrielOrganisateur) {
        Evenement evenement = trouverEvenement(evenementId);
        verifierProprietaire(evenement, courrielOrganisateur);
        if (inscriptionRepository.existsByEvenement(evenement)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de supprimer un événement auquel sont déjà inscrits des étudients");
        }
        evenementRepository.delete(evenement);
    }

    private EvenementReponse versReponse(Evenement evenement) {
        Integer placesOccupees = inscriptionRepository.countByEvenementAndStatutIn(evenement, STATUTS_OCCUPANT_PLACE);
        Integer placesRestantes = Math.max(0, evenement.getCapacite() - placesOccupees);
        return EvenementReponse.depuis(evenement, placesRestantes);
    }
    private Evenement trouverEvenement(Integer id) {
        return evenementRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Événement inexistant"));
    }
    private Utilisateur trouverUtilisateur(String courriel) {
        return utilisateurRepository.findByCourriel(courriel).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
    }
    private void  validerDates(LocalDateTime dateDebut, LocalDateTime dateFin) {
        if (!dateFin.isAfter(dateDebut)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date de fin doit être postérieure à la date de début");
        }
    }
    private void  verifierProprietaire(Evenement evenement, String courriel) {
        if (!evenement.getOrganisateur().getCourriel().equals(courriel)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous n'êtes pas l'organisateur de cet événement");
        }
    }
}
