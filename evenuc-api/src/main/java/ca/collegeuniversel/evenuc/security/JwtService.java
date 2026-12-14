package ca.collegeuniversel.evenuc.security;

import ca.collegeuniversel.evenuc.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;


@Service
public class JwtService {
    private final SecretKey cle;
    private final Long dureeMillis;

    public JwtService(@Value("${app.jwt.secret}") String secretBase64, @Value("${app.jwt.duree-minutes}") Long dureeMinutes) {
        this.cle = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretBase64));
        this.dureeMillis = dureeMinutes * 60_000;
    }

    public String generer(String courriel, Role role) {
        Date maintenant = new Date();
        return Jwts.builder()
                .subject(courriel)
                .claim("role", role.name())
                .issuedAt(maintenant)
                .expiration(new Date(maintenant.getTime() + dureeMillis))
                .signWith(cle)
                .compact();
    }

    public Claims lire(String jeton) {
        return Jwts.parser()
                .verifyWith(cle)
                .build()
                .parseSignedClaims(jeton)
                .getPayload();
    }
}
