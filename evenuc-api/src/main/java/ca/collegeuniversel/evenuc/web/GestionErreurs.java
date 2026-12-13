package ca.collegeuniversel.evenuc.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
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
    @ExceptionHandler
    public ResponseEntity<Map<String, Object>> statut(ResponseStatusException e) {
        HttpStatus httpStatus = HttpStatus.valueOf(e.getStatusCode().value());
        String message = String.valueOf(e.getReason().toString());
        LocalDateTime horodatage = LocalDateTime.now();
        return reponse(httpStatus, message, horodatage, null);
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
