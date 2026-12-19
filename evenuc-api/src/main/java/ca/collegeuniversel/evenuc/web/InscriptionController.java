package ca.collegeuniversel.evenuc.web;

import ca.collegeuniversel.evenuc.dto.InscriptionReponse;
import ca.collegeuniversel.evenuc.dto.InscriptionRequete;
import ca.collegeuniversel.evenuc.model.StatutInscription;
import ca.collegeuniversel.evenuc.service.InscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InscriptionController {
    private final InscriptionService inscriptionService;

    public InscriptionController(InscriptionService inscriptionService) {
        this.inscriptionService = inscriptionService;
    }

    @GetMapping("/evenements/{id}/inscriptions")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public List<InscriptionReponse> lister(@PathVariable Integer id, Authentication authentication) {
        String courriel = authentication.getName();
        return inscriptionService.lister(id, courriel);
    }

    @GetMapping("/moi/inscriptions")
    @PreAuthorize("hasRole('ETUDIANT')")
    public List<InscriptionReponse> listerMesInscriptions(Authentication authentication) {
        String courriel = authentication.getName();
        return inscriptionService.listerMesInscriptions(courriel);
    }

    @PostMapping("/evenements/{id}/inscriptions")
    @PreAuthorize("hasRole('ETUDIANT')")
    @ResponseStatus(HttpStatus.CREATED)
    public InscriptionReponse creer(@PathVariable Integer id, Authentication authentication) {
        String courriel = authentication.getName();
        return inscriptionService.inscrire(id, courriel);
    }

    @PatchMapping("/inscriptions/{id}/statut")
    public InscriptionReponse modifierStatut(@PathVariable Integer id, @Valid @RequestBody InscriptionRequete requete, Authentication authentication) {
        String courriel = authentication.getName();
        StatutInscription statut = requete.statut();
        return inscriptionService.modifierStatut(id, statut, courriel);
    }
}
