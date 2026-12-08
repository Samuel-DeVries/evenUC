package ca.collegeuniversel.evenuc.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;

@Converter
public class StatutEvenementConverter implements AttributeConverter<StatutEvenement, String> {
    @Override
    public String convertToDatabaseColumn(StatutEvenement statutEvenement) {
        return statutEvenement == null ? null : statutEvenement.name().toUpperCase(Locale.ROOT);
    }

    @Override
    public StatutEvenement convertToEntityAttribute(String valeur) {
        return valeur == null ? null : StatutEvenement.valueOf(valeur.toUpperCase(Locale.ROOT));
    }
}
