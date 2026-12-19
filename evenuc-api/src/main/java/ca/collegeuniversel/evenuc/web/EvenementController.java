package ca.collegeuniversel.evenuc.web;

import ca.collegeuniversel.evenuc.dto.CategorieReponse;
import ca.collegeuniversel.evenuc.dto.EvenementReponse;
import ca.collegeuniversel.evenuc.dto.EvenementRequete;
import ca.collegeuniversel.evenuc.model.Categorie;
import ca.collegeuniversel.evenuc.model.StatutEvenement;
import ca.collegeuniversel.evenuc.repository.CategorieRepository;
import ca.collegeuniversel.evenuc.repository.EvenementRepository;
import ca.collegeuniversel.evenuc.service.EvenementService;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/evenements")
public class EvenementController {
    private final EvenementService evenementService;

    public EvenementController(EvenementService evenementService) {
        this.evenementService = evenementService;
    }
    @GetMapping
    public List<EvenementReponse> lister(@RequestParam(required = false) Integer categorie, @RequestParam(required = false) String recherche) {
        return evenementService.lister(categorie, recherche);
    }

    @GetMapping("/{id}")
    public EvenementReponse details(@PathVariable Integer id) {
        return evenementService.details(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ORGANISATEUR')")
    @ResponseStatus(HttpStatus.CREATED)
    public EvenementReponse creer(@Valid @RequestBody EvenementRequete requete, Authentication authentication) {
        String courriel = authentication.getName();
        return evenementService.creer(requete, courriel);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public EvenementReponse modifier(@PathVariable Integer id, @Valid @RequestBody EvenementRequete requete, Authentication authentication) {
        String courriel = authentication.getName();
        return evenementService.modifier(id, requete, courriel);
    }

    @PatchMapping("/{id}/annuler")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public EvenementReponse annuler(@PathVariable Integer id, Authentication authentication) {
        String courriel = authentication.getName();
        return evenementService.annuler(id, courriel);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Integer id, Authentication authentication) {
        String courriel = authentication.getName();
        evenementService.supprimer(id, courriel);
    }
}
