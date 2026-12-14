package ca.collegeuniversel.evenuc.service;

import ca.collegeuniversel.evenuc.dto.UtilisateurReponse;
import ca.collegeuniversel.evenuc.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfilService {
    private final UtilisateurRepository utilisateurRepository;

    public ProfilService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    public UtilisateurReponse monProfil(String courriel) {
        return utilisateurRepository.findByCourriel(courriel).map(UtilisateurReponse::depuis).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Ce profil n'existe pas"));
    }
}
