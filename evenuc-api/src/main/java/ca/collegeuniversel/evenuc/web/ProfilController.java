package ca.collegeuniversel.evenuc.web;

import ca.collegeuniversel.evenuc.dto.UtilisateurReponse;
import ca.collegeuniversel.evenuc.repository.UtilisateurRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/moi")
public class ProfilController {
    private final UtilisateurRepository utilisateur;

    public ProfilController(UtilisateurRepository utilisateur) {
        this.utilisateur = utilisateur;
    }

    @GetMapping
    public UtilisateurReponse monProfil(Authentication authentication) {
        return utilisateur.findByCourriel(authentication.getName())
                .map(UtilisateurReponse::depuis)
                .orElseThrow();
    }
}
