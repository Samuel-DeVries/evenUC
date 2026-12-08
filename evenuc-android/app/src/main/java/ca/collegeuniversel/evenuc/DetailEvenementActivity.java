package ca.collegeuniversel.evenuc;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;

import ca.collegeuniversel.evenuc.api.ApiCallback;
import ca.collegeuniversel.evenuc.api.ApiClient;
import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.session.SessionManager;
import ca.collegeuniversel.evenuc.util.Fenetre;
import ca.collegeuniversel.evenuc.util.Formats;

/**
 * Détail d'un événement. Ouvert par un Intent qui contient l'id de l'événement (EXTRA_ID).
 * Le bouton « M'inscrire » n'est visible que pour un étudiant, et désactivé si l'événement est complet.
 */
public class DetailEvenementActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "evenement_id";

    private int idEvenement;
    private SessionManager session;
    private boolean inscriptionEnCours = false;

    private View contenu;
    private ProgressBar chargement;
    private TextView messageErreur;
    private TextView titre;
    private TextView categorie;
    private TextView debut;
    private TextView fin;
    private TextView lieu;
    private TextView organisateur;
    private TextView places;
    private TextView description;
    private TextView infoVisiteur;
    private Button boutonInscrire;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail_evenement);
        Fenetre.ajusterAuxBarres(findViewById(R.id.racine), true);

        idEvenement = getIntent().getIntExtra(EXTRA_ID, -1);
        if (idEvenement == -1) {
            finish();
            return;
        }
        session = new SessionManager(this);

        MaterialToolbar barre = findViewById(R.id.barre);
        setSupportActionBar(barre);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        contenu = findViewById(R.id.contenu);
        chargement = findViewById(R.id.chargement);
        messageErreur = findViewById(R.id.message_erreur);
        titre = findViewById(R.id.detail_titre);
        categorie = findViewById(R.id.detail_categorie);
        debut = findViewById(R.id.detail_debut);
        fin = findViewById(R.id.detail_fin);
        lieu = findViewById(R.id.detail_lieu);
        organisateur = findViewById(R.id.detail_organisateur);
        places = findViewById(R.id.detail_places);
        description = findViewById(R.id.detail_description);
        infoVisiteur = findViewById(R.id.info_visiteur);
        boutonInscrire = findViewById(R.id.bouton_inscrire);

        boutonInscrire.setOnClickListener(v -> demanderInscription());
    }

    /** On recharge à chaque retour sur l'écran pour avoir les places à jour. */
    @Override
    protected void onResume() {
        super.onResume();
        if (idEvenement != -1) {
            charger();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void charger() {
        chargement.setVisibility(View.VISIBLE);
        messageErreur.setVisibility(View.GONE);
        ApiClient.api(this).evenement(idEvenement).enqueue(new ApiCallback<Evenement>(this, this) {
            @Override
            public void onSucces(Evenement evenement) {
                chargement.setVisibility(View.GONE);
                if (evenement != null) {
                    afficher(evenement);
                }
            }

            @Override
            public void onErreur(String message) {
                chargement.setVisibility(View.GONE);
                contenu.setVisibility(View.GONE);
                messageErreur.setText(message);
                messageErreur.setVisibility(View.VISIBLE);
            }
        });
    }

    private void afficher(Evenement evenement) {
        contenu.setVisibility(View.VISIBLE);
        titre.setText(evenement.getTitre());
        categorie.setText(getString(R.string.detail_categorie, valeur(evenement.getCategorie())));
        debut.setText(getString(R.string.detail_debut, Formats.dateHeure(evenement.getDateDebut())));
        fin.setText(getString(R.string.detail_fin, Formats.dateHeure(evenement.getDateFin())));
        lieu.setText(getString(R.string.detail_lieu, valeur(evenement.getLieu())));
        organisateur.setText(getString(R.string.detail_organisateur, valeur(evenement.getOrganisateur())));
        description.setText(evenement.getDescription());

        afficherPlaces(evenement);
        afficherBouton(evenement);
    }

    private void afficherPlaces(Evenement evenement) {
        int couleur;
        if (!evenement.estPublie()) {
            places.setText(Evenement.ANNULE.equals(evenement.getStatut())
                    ? R.string.evenement_annule : R.string.evenement_termine);
            couleur = R.color.statut_annulee;
        } else if (evenement.estComplet()) {
            places.setText(R.string.complet);
            couleur = R.color.statut_refusee;
        } else {
            int restantes = evenement.getPlacesRestantes();
            places.setText(getResources().getQuantityString(R.plurals.detail_places,
                    restantes, restantes, evenement.getCapacite()));
            couleur = R.color.statut_confirmee;
        }
        places.getBackground().mutate().setTint(ContextCompat.getColor(this, couleur));
    }

    private void afficherBouton(Evenement evenement) {
        boolean etudiant = session.estEtudiant();
        boutonInscrire.setVisibility(etudiant ? View.VISIBLE : View.GONE);
        infoVisiteur.setVisibility(session.estConnecte() ? View.GONE : View.VISIBLE);

        boolean ouvert = evenement.estPublie() && !evenement.estComplet()
                && !Formats.estCommence(evenement.getDateDebut());
        if (evenement.estPublie() && evenement.estComplet()) {
            boutonInscrire.setText(R.string.complet);
        } else if (!ouvert) {
            boutonInscrire.setText(R.string.inscriptions_fermees);
        } else {
            boutonInscrire.setText(R.string.bouton_inscrire);
        }
        boutonInscrire.setEnabled(ouvert && !inscriptionEnCours);
    }

    /**
     * Le serveur applique toutes les règles (doublon, capacité, événement commencé...).
     * Il renvoie un message clair en cas de refus, que l'on affiche tel quel.
     */
    private void demanderInscription() {
        inscriptionEnCours = true;
        boutonInscrire.setEnabled(false);
        ApiClient.api(this).demanderInscription(idEvenement).enqueue(new ApiCallback<Void>(this, this) {
            @Override
            public void onSucces(Void corps) {
                inscriptionEnCours = false;
                Toast.makeText(DetailEvenementActivity.this, R.string.inscription_envoyee, Toast.LENGTH_LONG).show();
                charger();
            }

            @Override
            public void onErreur(String message) {
                inscriptionEnCours = false;
                boutonInscrire.setEnabled(true);
                Toast.makeText(DetailEvenementActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String valeur(String texte) {
        return texte == null ? getString(R.string.valeur_absente) : texte;
    }
}
