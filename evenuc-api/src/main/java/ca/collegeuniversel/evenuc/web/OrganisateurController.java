package ca.collegeuniversel.evenuc.web;

import ca.collegeuniversel.evenuc.dto.EvenementReponse;
import ca.collegeuniversel.evenuc.service.EvenementService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/organisateur")
public class OrganisateurController {
private final EvenementService evenementService;

    public OrganisateurController(EvenementService evenementService) {
        this.evenementService = evenementService;
    }

    @GetMapping("/evenements")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public List<EvenementReponse> lister(Authentication authentication) {
        String courriel = authentication.getName();
        return evenementService.listerParOrganisateur(courriel);
    }
}
