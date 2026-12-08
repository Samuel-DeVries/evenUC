package ca.collegeuniversel.evenuc.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Locale;

@Converter
public class StatutInscriptionConverter implements AttributeConverter<StatutInscription, String> {
    @Override
    public String convertToDatabaseColumn(StatutInscription statutInscription) {
        return statutInscription == null ? null : statutInscription.name().toUpperCase(Locale.ROOT);
    }
    @Override
    public StatutInscription convertToEntityAttribute(String valeur) {
        return valeur == null ? null : StatutInscription.valueOf(valeur.toUpperCase(Locale.ROOT));
    }
}
