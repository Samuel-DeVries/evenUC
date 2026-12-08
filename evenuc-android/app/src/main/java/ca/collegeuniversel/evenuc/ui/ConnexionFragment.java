package ca.collegeuniversel.evenuc.ui;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import ca.collegeuniversel.evenuc.MainActivity;
import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.api.ApiCallback;
import ca.collegeuniversel.evenuc.api.ApiClient;
import ca.collegeuniversel.evenuc.model.CompteRequete;
import ca.collegeuniversel.evenuc.model.ConnexionReponse;
import ca.collegeuniversel.evenuc.model.ConnexionRequete;
import ca.collegeuniversel.evenuc.session.SessionManager;

/** Formulaire de connexion. Un bouton le transforme en formulaire de création de compte. */
public class ConnexionFragment extends Fragment {

    private static final String CLE_MODE_INSCRIPTION = "mode_inscription";
    private static final int LONGUEUR_MIN_MOT_DE_PASSE = 8;

    private boolean modeInscription;

    private TextView titre;
    private TextView libelleRole;
    private TextView messageErreur;
    private TextInputLayout champNom;
    private TextInputLayout champCourriel;
    private TextInputLayout champMotDePasse;
    private TextInputEditText saisieNom;
    private TextInputEditText saisieCourriel;
    private TextInputEditText saisieMotDePasse;
    private RadioGroup groupeRole;
    private Button boutonValider;
    private Button boutonBasculer;
    private ProgressBar chargement;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup conteneur,
                             @Nullable Bundle etat) {
        return inflater.inflate(R.layout.fragment_connexion, conteneur, false);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        super.onViewCreated(vue, etat);
        titre = vue.findViewById(R.id.titre_formulaire);
        libelleRole = vue.findViewById(R.id.libelle_role);
        messageErreur = vue.findViewById(R.id.message_erreur);
        champNom = vue.findViewById(R.id.champ_nom);
        champCourriel = vue.findViewById(R.id.champ_courriel);
        champMotDePasse = vue.findViewById(R.id.champ_mot_de_passe);
        saisieNom = vue.findViewById(R.id.saisie_nom);
        saisieCourriel = vue.findViewById(R.id.saisie_courriel);
        saisieMotDePasse = vue.findViewById(R.id.saisie_mot_de_passe);
        groupeRole = vue.findViewById(R.id.groupe_role);
        boutonValider = vue.findViewById(R.id.bouton_valider);
        boutonBasculer = vue.findViewById(R.id.bouton_basculer);
        chargement = vue.findViewById(R.id.chargement);

        if (etat != null) {
            modeInscription = etat.getBoolean(CLE_MODE_INSCRIPTION, false);
        }

        boutonBasculer.setOnClickListener(v -> {
            modeInscription = !modeInscription;
            effacerErreurs();
            afficherMode();
        });
        boutonValider.setOnClickListener(v -> valider());
        afficherMode();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle etat) {
        super.onSaveInstanceState(etat);
        etat.putBoolean(CLE_MODE_INSCRIPTION, modeInscription);
    }

    /** Montre ou cache le nom et le rôle selon qu'on se connecte ou qu'on crée un compte. */
    private void afficherMode() {
        int visibilite = modeInscription ? View.VISIBLE : View.GONE;
        champNom.setVisibility(visibilite);
        libelleRole.setVisibility(visibilite);
        groupeRole.setVisibility(visibilite);
        titre.setText(modeInscription ? R.string.titre_inscription : R.string.titre_connexion);
        boutonValider.setText(modeInscription ? R.string.bouton_creer_compte : R.string.bouton_connexion);
        boutonBasculer.setText(modeInscription ? R.string.bascule_vers_connexion : R.string.bascule_vers_inscription);
    }

    // ---------- validation côté client (pour le confort; le serveur revérifie tout) ----------

    private void valider() {
        effacerErreurs();
        String nom = texte(saisieNom);
        String courriel = texte(saisieCourriel);
        // Le mot de passe n'est pas « trimé » : les espaces comptent
        String motDePasse = saisieMotDePasse.getText() == null ? "" : saisieMotDePasse.getText().toString();

        boolean valide = true;
        if (modeInscription && nom.isEmpty()) {
            champNom.setError(getString(R.string.erreur_nom_vide));
            valide = false;
        }
        if (courriel.isEmpty()) {
            champCourriel.setError(getString(R.string.erreur_courriel_vide));
            valide = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(courriel).matches()) {
            champCourriel.setError(getString(R.string.erreur_courriel_invalide));
            valide = false;
        }
        if (motDePasse.isEmpty()) {
            champMotDePasse.setError(getString(R.string.erreur_mdp_vide));
            valide = false;
        } else if (motDePasse.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            champMotDePasse.setError(getString(R.string.erreur_mdp_court));
            valide = false;
        }
        if (!valide) {
            return;
        }

        if (modeInscription) {
            creerCompte(nom, courriel, motDePasse, roleChoisi());
        } else {
            seConnecter(courriel, motDePasse);
        }
    }

    private String roleChoisi() {
        if (groupeRole.getCheckedRadioButtonId() == R.id.role_organisateur) {
            return SessionManager.ROLE_ORGANISATEUR;
        }
        return SessionManager.ROLE_ETUDIANT;
    }

    private String texte(TextInputEditText saisie) {
        return saisie.getText() == null ? "" : saisie.getText().toString().trim();
    }

    private void effacerErreurs() {
        champNom.setError(null);
        champCourriel.setError(null);
        champMotDePasse.setError(null);
        messageErreur.setVisibility(View.GONE);
    }

    // ---------- appels à l'API ----------

    private void seConnecter(String courriel, String motDePasse) {
        enCours(true);
        ApiClient.api(requireContext())
                .connexion(new ConnexionRequete(courriel, motDePasse))
                .enqueue(new ApiCallback<ConnexionReponse>(requireContext(), getViewLifecycleOwner(), false) {
                    @Override
                    public void onSucces(ConnexionReponse reponse) {
                        if (reponse == null || reponse.getToken() == null) {
                            onErreur(getString(R.string.erreur_inconnue));
                            return;
                        }
                        new SessionManager(requireContext())
                                .ouvrir(reponse.getToken(), reponse.getNom(), reponse.getRole());
                        // L'étudiant arrive sur la liste des événements, l'organisateur sur « Mes événements »
                        ((MainActivity) requireActivity()).rafraichirNavigation();
                    }

                    @Override
                    public void onErreur(String message) {
                        enCours(false);
                        afficherErreur(message);
                    }
                });
    }

    private void creerCompte(String nom, String courriel, String motDePasse, String role) {
        enCours(true);
        ApiClient.api(requireContext())
                .creerCompte(new CompteRequete(nom, courriel, motDePasse, role))
                .enqueue(new ApiCallback<Void>(requireContext(), getViewLifecycleOwner(), false) {
                    @Override
                    public void onSucces(Void corps) {
                        // Compte créé : on connecte tout de suite la personne avec les mêmes identifiants
                        seConnecter(courriel, motDePasse);
                    }

                    @Override
                    public void onErreur(String message) {
                        enCours(false);
                        afficherErreur(message);
                    }
                });
    }

    private void enCours(boolean actif) {
        chargement.setVisibility(actif ? View.VISIBLE : View.GONE);
        boutonValider.setEnabled(!actif);
        boutonBasculer.setEnabled(!actif);
        if (actif) {
            messageErreur.setVisibility(View.GONE);
        }
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setVisibility(View.VISIBLE);
    }
}
