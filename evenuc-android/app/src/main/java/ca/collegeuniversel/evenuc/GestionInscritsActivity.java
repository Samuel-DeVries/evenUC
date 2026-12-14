package ca.collegeuniversel.evenuc;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

import ca.collegeuniversel.evenuc.api.ApiCallback;
import ca.collegeuniversel.evenuc.api.ApiClient;
import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.model.Inscription;
import ca.collegeuniversel.evenuc.model.StatutRequete;
import ca.collegeuniversel.evenuc.ui.InscritAdapter;
import ca.collegeuniversel.evenuc.util.Fenetre;

/**
 * Gestion des inscrits d'un événement (organisateur). Ouvert par un Intent avec l'id de l'événement.
 * L'en-tête montre le remplissage (ex. « 28 / 40 confirmés »); les boutons changent le statut des demandes.
 */
public class GestionInscritsActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "evenement_id";

    private int idEvenement;
    private boolean requeteEnCours = false;

    private TextView entete;
    private TextView messageVide;
    private ProgressBar chargement;
    private InscritAdapter adaptateur;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gestion_inscrits);
        Fenetre.ajusterAuxBarres(findViewById(R.id.racine), true);

        idEvenement = getIntent().getIntExtra(EXTRA_ID, -1);
        if (idEvenement == -1) {
            finish();
            return;
        }

        MaterialToolbar barre = findViewById(R.id.barre);
        setSupportActionBar(barre);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        entete = findViewById(R.id.entete_remplissage);
        messageVide = findViewById(R.id.message_vide);
        chargement = findViewById(R.id.chargement);
        RecyclerView liste = findViewById(R.id.liste);

        adaptateur = new InscritAdapter(this::changerStatut);
        liste.setLayoutManager(new LinearLayoutManager(this));
        liste.setAdapter(adaptateur);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (idEvenement != -1) {
            chargerEvenement();
            chargerInscrits();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /** L'en-tête vient de l'événement : « places occupées / capacité » calculé par le serveur. */
    private void chargerEvenement() {
        ApiClient.api(this).evenement(idEvenement).enqueue(new ApiCallback<Evenement>(this, this) {
            @Override
            public void onSucces(Evenement evenement) {
                if (evenement == null) {
                    return;
                }
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(evenement.getTitre());
                }
                entete.setText(getString(R.string.confirmes_sur_capacite,
                        evenement.getPlacesOccupees(), evenement.getCapacite()));
                entete.setVisibility(View.VISIBLE);
            }

            @Override
            public void onErreur(String message) {
                entete.setVisibility(View.GONE);
            }
        });
    }

    private void chargerInscrits() {
        chargement.setVisibility(View.VISIBLE);
        messageVide.setVisibility(View.GONE);
        ApiClient.api(this).inscritsDeLEvenement(idEvenement)
                .enqueue(new ApiCallback<List<Inscription>>(this, this) {
                    @Override
                    public void onSucces(List<Inscription> inscriptions) {
                        chargement.setVisibility(View.GONE);
                        adaptateur.remplacer(inscriptions);
                        if (inscriptions == null || inscriptions.isEmpty()) {
                            messageVide.setText(R.string.aucun_inscrit);
                            messageVide.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onErreur(String message) {
                        chargement.setVisibility(View.GONE);
                        adaptateur.remplacer(null);
                        messageVide.setText(message);
                        messageVide.setVisibility(View.VISIBLE);
                    }
                });
    }

    /**
     * Confirmer, refuser, présent ou absent : le serveur vérifie la propriété (403), la transition (400)
     * et la capacité (409 si l'événement est complet). Son message d'erreur est affiché tel quel.
     */
    private void changerStatut(Inscription inscription, String nouveauStatut) {
        if (requeteEnCours) {
            return;
        }
        requeteEnCours = true;
        ApiClient.api(this)
                .changerStatut(inscription.getId(), new StatutRequete(nouveauStatut))
                .enqueue(new ApiCallback<Void>(this, this) {
                    @Override
                    public void onSucces(Void corps) {
                        requeteEnCours = false;
                        chargerEvenement();
                        chargerInscrits();
                    }

                    @Override
                    public void onErreur(String message) {
                        requeteEnCours = false;
                        Toast.makeText(GestionInscritsActivity.this, message, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
