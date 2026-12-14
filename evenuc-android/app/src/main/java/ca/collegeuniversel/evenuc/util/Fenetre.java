package ca.collegeuniversel.evenuc.util;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Mode bord à bord : évite que le contenu passe sous la barre d'état et la barre de navigation,
 * et le remonte au-dessus du clavier pour que les formulaires restent visibles.
 */
public final class Fenetre {

    private Fenetre() {
    }

    /**
     * @param aussiEnBas faux quand un BottomNavigationView gère lui-même la marge du bas
     */
    public static void ajusterAuxBarres(View racine, boolean aussiEnBas) {
        ViewCompat.setOnApplyWindowInsetsListener(racine, (vue, insets) -> {
            Insets barres = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets clavier = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bas = Math.max(aussiEnBas ? barres.bottom : 0, clavier.bottom);
            vue.setPadding(barres.left, barres.top, barres.right, bas);
            return insets;
        });
    }
}
