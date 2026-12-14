package ca.collegeuniversel.evenuc.session;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Garde le jeton JWT et l'identité de l'utilisateur connecté dans les SharedPreferences.
 * Effacer ces valeurs = se déconnecter.
 */
public class SessionManager {

    public static final String ROLE_ETUDIANT = "ETUDIANT";
    public static final String ROLE_ORGANISATEUR = "ORGANISATEUR";

    private static final String FICHIER = "evenuc_session";
    private static final String CLE_TOKEN = "token";
    private static final String CLE_NOM = "nom";
    private static final String CLE_ROLE = "role";

    private final SharedPreferences prefs;

    public SessionManager(Context contexte) {
        prefs = contexte.getApplicationContext().getSharedPreferences(FICHIER, Context.MODE_PRIVATE);
    }

    public void ouvrir(String token, String nom, String role) {
        prefs.edit()
                .putString(CLE_TOKEN, token)
                .putString(CLE_NOM, nom)
                .putString(CLE_ROLE, role)
                .apply();
    }

    public void fermer() {
        prefs.edit().clear().apply();
    }

    public boolean estConnecte() {
        return getToken() != null;
    }

    public boolean estEtudiant() {
        return ROLE_ETUDIANT.equals(getRole());
    }

    public boolean estOrganisateur() {
        return ROLE_ORGANISATEUR.equals(getRole());
    }

    public String getToken() {
        return prefs.getString(CLE_TOKEN, null);
    }

    public String getNom() {
        return prefs.getString(CLE_NOM, null);
    }

    public String getRole() {
        return prefs.getString(CLE_ROLE, null);
    }
}
