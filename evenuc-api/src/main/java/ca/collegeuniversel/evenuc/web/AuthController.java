package ca.collegeuniversel.evenuc.web;

import ca.collegeuniversel.evenuc.dto.ConnexionRequete;
import ca.collegeuniversel.evenuc.dto.CreationRequete;
import ca.collegeuniversel.evenuc.dto.TokenReponse;
import ca.collegeuniversel.evenuc.dto.UtilisateurReponse;
import ca.collegeuniversel.evenuc.service.AuthService;
import jakarta.validation.Valid;
import org.antlr.v4.runtime.Token;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurReponse inscire(@Valid @RequestBody CreationRequete requete) {
        return authService.inscrire(requete);
    }

    @PostMapping("/connexion")
    public TokenReponse connecter(@Valid @RequestBody ConnexionRequete requete) {
        return authService.connecter(requete);
    }
}
