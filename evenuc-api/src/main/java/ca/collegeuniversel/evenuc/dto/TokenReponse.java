package ca.collegeuniversel.evenuc.dto;

import ca.collegeuniversel.evenuc.model.Role;

public record TokenReponse(String token, String type, String nom, Role role) {
}
