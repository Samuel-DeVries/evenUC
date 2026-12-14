package ca.collegeuniversel.evenuc;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import ca.collegeuniversel.evenuc.session.SessionManager;
import ca.collegeuniversel.evenuc.ui.ConnexionFragment;
import ca.collegeuniversel.evenuc.ui.EvenementsFragment;
import ca.collegeuniversel.evenuc.ui.FormulaireEvenementFragment;
import ca.collegeuniversel.evenuc.ui.MesEvenementsFragment;
import ca.collegeuniversel.evenuc.ui.MesInscriptionsFragment;
import ca.collegeuniversel.evenuc.ui.ProfilFragment;
import ca.collegeuniversel.evenuc.util.Fenetre;

/**
 * Écran principal : un conteneur de fragments et une barre de navigation du bas.
 * Les onglets changent selon la personne connectée (visiteur, étudiant, organisateur).
 */
public class MainActivity extends AppCompatActivity {

    /** Ajouté à l'Intent quand le jeton a expiré (voir ApiCallback). */
    public static final String EXTRA_SESSION_EXPIREE = "session_expiree";

    private SessionManager session;
    private BottomNavigationView navigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        Fenetre.ajusterAuxBarres(findViewById(R.id.main), false);

        session = new SessionManager(this);
        navigation = findViewById(R.id.navigation);
        navigation.setOnItemSelectedListener(item -> {
            afficher(fragmentPour(item.getItemId()));
            return true;
        });

        boolean premiereCreation = savedInstanceState == null;
        construireNavigation(premiereCreation);

        if (premiereCreation && getIntent().getBooleanExtra(EXTRA_SESSION_EXPIREE, false)) {
            Toast.makeText(this, R.string.session_expiree, Toast.LENGTH_LONG).show();
            navigation.setSelectedItemId(R.id.nav_connexion);
        }
    }

    /** Change d'onglet depuis un fragment (ex. après avoir créé un événement). */
    public void afficherOnglet(int idOnglet) {
        navigation.setSelectedItemId(idOnglet);
    }

    /** Appelée après une connexion ou une déconnexion : on reconstruit les onglets. */
    public void rafraichirNavigation() {
        construireNavigation(true);
    }

    private void construireNavigation(boolean choisirLePremier) {
        int menu;
        int premierOnglet;
        if (session.estOrganisateur()) {
            menu = R.menu.menu_organisateur;
            premierOnglet = R.id.nav_mes_evenements;
        } else if (session.estEtudiant()) {
            menu = R.menu.menu_etudiant;
            premierOnglet = R.id.nav_evenements;
        } else {
            menu = R.menu.menu_visiteur;
            premierOnglet = R.id.nav_evenements;
        }

        navigation.getMenu().clear();
        navigation.inflateMenu(menu);
        if (choisirLePremier) {
            navigation.setSelectedItemId(premierOnglet);
        }
    }

    private Fragment fragmentPour(int idOnglet) {
        if (idOnglet == R.id.nav_connexion) return new ConnexionFragment();
        if (idOnglet == R.id.nav_mes_inscriptions) return new MesInscriptionsFragment();
        if (idOnglet == R.id.nav_mes_evenements) return new MesEvenementsFragment();
        if (idOnglet == R.id.nav_creer) return new FormulaireEvenementFragment();
        if (idOnglet == R.id.nav_profil) return new ProfilFragment();
        return new EvenementsFragment();
    }

    private void afficher(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.conteneur, fragment)
                .commit();
    }
}
