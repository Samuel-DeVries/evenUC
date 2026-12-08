package ca.collegeuniversel.evenuc.util;

import android.content.Context;

import androidx.core.content.ContextCompat;

import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.model.Inscription;

/** Texte et couleur du badge d'un statut d'inscription. */
public final class StatutUi {

    private StatutUi() {
    }

    public static String libelle(Context contexte, String statut) {
        return contexte.getString(ressourceTexte(statut));
    }

    public static int couleur(Context contexte, String statut) {
        return ContextCompat.getColor(contexte, ressourceCouleur(statut));
    }

    /** Statut d'un événement (PUBLIE, ANNULE, TERMINE) pour l'écran « Mes événements ». */
    public static String libelleEvenement(Context contexte, String statut) {
        if (Evenement.PUBLIE.equals(statut)) return contexte.getString(R.string.statut_evenement_publie);
        if (Evenement.ANNULE.equals(statut)) return contexte.getString(R.string.statut_evenement_annule);
        return contexte.getString(R.string.statut_evenement_termine);
    }

    public static int couleurEvenement(Context contexte, String statut) {
        int couleur = R.color.statut_annulee;                       // TERMINE : gris
        if (Evenement.PUBLIE.equals(statut)) couleur = R.color.statut_confirmee;
        if (Evenement.ANNULE.equals(statut)) couleur = R.color.statut_refusee;
        return ContextCompat.getColor(contexte, couleur);
    }

    private static int ressourceTexte(String statut) {
        if (Inscription.EN_ATTENTE.equals(statut)) return R.string.statut_en_attente;
        if (Inscription.CONFIRMEE.equals(statut)) return R.string.statut_confirmee;
        if (Inscription.REFUSEE.equals(statut)) return R.string.statut_refusee;
        if (Inscription.ANNULEE.equals(statut)) return R.string.statut_annulee;
        if (Inscription.PRESENT.equals(statut)) return R.string.statut_present;
        return R.string.statut_absent;
    }

    private static int ressourceCouleur(String statut) {
        if (Inscription.EN_ATTENTE.equals(statut)) return R.color.statut_en_attente;
        if (Inscription.CONFIRMEE.equals(statut)) return R.color.statut_confirmee;
        if (Inscription.REFUSEE.equals(statut)) return R.color.statut_refusee;
        if (Inscription.ANNULEE.equals(statut)) return R.color.statut_annulee;
        if (Inscription.PRESENT.equals(statut)) return R.color.statut_present;
        return R.color.statut_absent;
    }
}
