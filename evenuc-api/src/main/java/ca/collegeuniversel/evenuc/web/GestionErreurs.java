package ca.collegeuniversel.evenuc.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GestionErreurs {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> donneesInvalides(MethodArgumentNotValidException e) {
        Map<String, String> champs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(fieldError -> champs.put(fieldError.getField(), fieldError.getDefaultMessage()));
        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        String message = "Données invalides";
        LocalDateTime horodatage = LocalDateTime.now();
        return reponse(httpStatus, message, horodatage, champs);
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> statut(ResponseStatusException e) {
        HttpStatus httpStatus = HttpStatus.valueOf(e.getStatusCode().value());
        LocalDateTime horodatage = LocalDateTime.now();
        return reponse(httpStatus, e.getReason(), horodatage, null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> identifiantsInvalides(AuthenticationException e) {
        LocalDateTime horodatage = LocalDateTime.now();
        return reponse(HttpStatus.UNAUTHORIZED, "Courriel ou mot de passe incorrect", horodatage, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> accesRefuse(AccessDeniedException e) {
        LocalDateTime horodatage = LocalDateTime.now();
        return reponse(HttpStatus.FORBIDDEN, "Accès refusé", horodatage, null);
    }
    private ResponseEntity<Map<String, Object>> reponse(HttpStatus status, String message, LocalDateTime horodatage, Map<String, String> champs) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("statut", status.value());
        corps.put("message", message);
        corps.put("horodatage", horodatage);
        if (champs != null) {
            corps.put("champs", champs);
        }
        return ResponseEntity.status(status).body(corps);
    }
}
