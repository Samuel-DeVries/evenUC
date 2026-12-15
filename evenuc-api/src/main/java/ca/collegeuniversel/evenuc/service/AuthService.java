package ca.collegeuniversel.evenuc.service;

import ca.collegeuniversel.evenuc.dto.ConnexionRequete;
import ca.collegeuniversel.evenuc.dto.CreationRequete;
import ca.collegeuniversel.evenuc.dto.TokenReponse;
import ca.collegeuniversel.evenuc.dto.UtilisateurReponse;
import ca.collegeuniversel.evenuc.model.Utilisateur;
import ca.collegeuniversel.evenuc.repository.UtilisateurRepository;
import ca.collegeuniversel.evenuc.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpHeaders;

@Service
public class AuthService {
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public UtilisateurReponse inscrire(CreationRequete requete) {
        if (utilisateurRepository.existsByCourriel(requete.courriel())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce courriel est déjà utilisé");
        }
        Utilisateur nouveau = new Utilisateur(requete.nom(), requete.courriel(), passwordEncoder.encode(requete.MotDePasse()), requete.role());
        return UtilisateurReponse.depuis(utilisateurRepository.save(nouveau));
    }

    public TokenReponse connecter(ConnexionRequete requete) {
        var identifiants = new UsernamePasswordAuthenticationToken(requete.courriel(), requete.motDePasse());
        authenticationManager.authenticate(identifiants);
        Utilisateur utilisateur = utilisateurRepository.findByCourriel(requete.courriel()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        String jeton = jwtService.generer(utilisateur.getCourriel(), utilisateur.getRole());
        return new TokenReponse(jeton, "Bearer", utilisateur.getNom(), utilisateur.getRole());
    }
}
