package ca.collegeuniversel.evenuc.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ClaimsMutator;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain chaine) throws ServletException, IOException {
        String entete = requete.getHeader(HttpHeaders.AUTHORIZATION);
        if (entete != null && entete.startsWith("Bearer ")) {
            try {
                Claims claims = jwtService.lire(entete.substring(7));
                String role = = claims.get("role", String.class);
                var autorite = new SimpleGrantedAuthority("ROLE_" + role);
                var authentification = new UsernamePasswordAuthenticationToken(claims.getSubject(), null, List.of(autorite));
                SecurityContextHolder.getContext().setAuthentication(authentification);
            } catch (JwtException | IllegalArgumentException e) {

            }
        }
        chaine.doFilter(requete, reponse);
    }
}
