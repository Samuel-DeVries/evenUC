package ca.collegeuniversel.evenuc.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;
@Converter
public class RoleConverter implements AttributeConverter<Role, String> {
    @Override
    public String convertToDatabaseColumn(Role role) {
        return role == null ? null : role.name().toUpperCase(Locale.ROOT);
    }

    @Override
    public Role convertToEntityAttribute(String valeur) {
        return valeur == null ? null : Role.valueOf(valeur.toUpperCase(Locale.ROOT));
    }
}
