package ca.collegeuniversel.evenuc.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Conversion des dates ISO-8601 de l'API en texte lisible. */
public final class Formats {

    private static final DateTimeFormatter AFFICHAGE =
            DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.CANADA_FRENCH);

    private Formats() {
    }

    /** Retourne null si la date est absente ou illisible. */
    public static LocalDateTime analyser(String iso) {
        if (iso == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(iso);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String dateHeure(String iso) {
        LocalDateTime date = analyser(iso);
        if (date != null) {
            return date.format(AFFICHAGE);
        }
        return iso == null ? "" : iso;
    }

    /** Texte lisible à partir d'une date déjà analysée. */
    public static String formater(LocalDateTime date) {
        return date.format(AFFICHAGE);
    }

    /** Format attendu par l'API : 2026-12-18T13:00:00 (les secondes sont toujours écrites). */
    public static String versIso(LocalDateTime date) {
        return date.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    /** Vrai si la date de début est déjà passée (le serveur fait la vérification officielle). */
    public static boolean estCommence(String iso) {
        LocalDateTime date = analyser(iso);
        return date != null && !date.isAfter(LocalDateTime.now());
    }
}
