package ca.collegeuniversel.evenuc.util;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;

import java.time.LocalDateTime;
import java.util.function.Consumer;

/** Affiche d'abord un DatePickerDialog, puis un TimePickerDialog, et retourne la date et l'heure choisies. */
public final class SelecteurDateHeure {

    private SelecteurDateHeure() {
    }

    /**
     * @param depart valeur affichée au départ (demain à la même heure si null)
     * @param auChoix appelée seulement si la personne va au bout des deux boîtes de dialogue
     */
    public static void afficher(Context contexte, LocalDateTime depart, Consumer<LocalDateTime> auChoix) {
        LocalDateTime base = depart != null
                ? depart
                : LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0);

        DatePickerDialog.OnDateSetListener quandDateChoisie = (vueDate, annee, mois, jour) -> {
            TimePickerDialog.OnTimeSetListener quandHeureChoisie = (vueHeure, heure, minute) ->
                    auChoix.accept(LocalDateTime.of(annee, mois + 1, jour, heure, minute));
            new TimePickerDialog(contexte, quandHeureChoisie, base.getHour(), base.getMinute(), true).show();
        };

        // Les mois du DatePickerDialog vont de 0 à 11
        new DatePickerDialog(contexte, quandDateChoisie,
                base.getYear(), base.getMonthValue() - 1, base.getDayOfMonth()).show();
    }
}
