package ca.collegeuniversel.evenuc.security;

import ca.collegeuniversel.evenuc.model.Utilisateur;
import ca.collegeuniversel.evenuc.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UtilisateurDetailsService implements UserDetailsService {
    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String courriel) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByCourriel(courriel).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte inexistant"));
        return User.withUsername(utilisateur.getCourriel())
                .password(utilisateur.getMotDePasse())
                .roles(utilisateur.getRole().name())
                .build();
    }
}
