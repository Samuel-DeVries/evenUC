package ca.collegeuniversel.evenuc.web;

import ca.collegeuniversel.evenuc.dto.UtilisateurReponse;
import ca.collegeuniversel.evenuc.service.ProfilService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/moi")
public class ProfilController {
    private final ProfilService profilService;

    public ProfilController(ProfilService profilService) {
        this.profilService = profilService;
    }

    @GetMapping
    public UtilisateurReponse monProfil(Authentication authentication) {
        String courriel = authentication.getName();
        return profilService.monProfil(courriel);
    }
}
