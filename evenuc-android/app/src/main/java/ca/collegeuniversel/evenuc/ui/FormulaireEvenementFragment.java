package ca.collegeuniversel.evenuc.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ca.collegeuniversel.evenuc.MainActivity;
import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.api.ApiCallback;
import ca.collegeuniversel.evenuc.api.ApiClient;
import ca.collegeuniversel.evenuc.model.Categorie;
import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.model.EvenementRequete;
import ca.collegeuniversel.evenuc.util.Formats;
import ca.collegeuniversel.evenuc.util.SelecteurDateHeure;
import retrofit2.Call;

/**
 * Formulaire d'événement, utilisé de deux façons :
 * - onglet « Créer » (aucun argument)  : création, POST /api/evenements
 * - FormulaireEvenementActivity (id)   : modification, PUT /api/evenements/{id}, avec le bouton « Annuler l'événement »
 */
public class FormulaireEvenementFragment extends Fragment {

    private static final String ARG_ID = "evenement_id";
    private static final String CLE_DEBUT = "debut";
    private static final String CLE_FIN = "fin";
    private static final int CAPACITE_MAX = 32767;      // la colonne est un SMALLINT

    private int idEvenement = -1;                       // -1 = création
    private LocalDateTime debut;
    private LocalDateTime fin;
    private List<Categorie> choixCategories;            // null tant que les catégories ne sont pas chargées

    private TextView titreFormulaire;
    private TextView erreurCategorie;
    private TextView erreurDates;
    private TextView messageErreur;
    private TextInputLayout champTitre;
    private TextInputLayout champLieu;
    private TextInputLayout champCapacite;
    private TextInputEditText saisieTitre;
    private TextInputEditText saisieDescription;
    private TextInputEditText saisieLieu;
    private TextInputEditText saisieCapacite;
    private Spinner spinnerCategorie;
    private Button boutonDebut;
    private Button boutonFin;
    private Button boutonEnregistrer;
    private Button boutonAnnulerEvenement;
    private ProgressBar chargement;

    public static FormulaireEvenementFragment pourModification(int idEvenement) {
        FormulaireEvenementFragment fragment = new FormulaireEvenementFragment();
        Bundle arguments = new Bundle();
        arguments.putInt(ARG_ID, idEvenement);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle etat) {
        super.onCreate(etat);
        if (getArguments() != null) {
            idEvenement = getArguments().getInt(ARG_ID, -1);
        }
        if (etat != null) {
            debut = Formats.analyser(etat.getString(CLE_DEBUT));
            fin = Formats.analyser(etat.getString(CLE_FIN));
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup conteneur,
                             @Nullable Bundle etat) {
        return inflater.inflate(R.layout.fragment_formulaire_evenement, conteneur, false);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        super.onViewCreated(vue, etat);
        titreFormulaire = vue.findViewById(R.id.form_titre);
        erreurCategorie = vue.findViewById(R.id.erreur_categorie);
        erreurDates = vue.findViewById(R.id.erreur_dates);
        messageErreur = vue.findViewById(R.id.message_erreur);
        champTitre = vue.findViewById(R.id.champ_titre);
        champLieu = vue.findViewById(R.id.champ_lieu);
        champCapacite = vue.findViewById(R.id.champ_capacite);
        saisieTitre = vue.findViewById(R.id.saisie_titre);
        saisieDescription = vue.findViewById(R.id.saisie_description);
        saisieLieu = vue.findViewById(R.id.saisie_lieu);
        saisieCapacite = vue.findViewById(R.id.saisie_capacite);
        spinnerCategorie = vue.findViewById(R.id.spinner_categorie);
        boutonDebut = vue.findViewById(R.id.bouton_debut);
        boutonFin = vue.findViewById(R.id.bouton_fin);
        boutonEnregistrer = vue.findViewById(R.id.bouton_enregistrer);
        boutonAnnulerEvenement = vue.findViewById(R.id.bouton_annuler_evenement);
        chargement = vue.findViewById(R.id.chargement);

        // Dans l'activité de modification, le titre est déjà dans la barre du haut
        titreFormulaire.setVisibility(modeCreation() ? View.VISIBLE : View.GONE);

        boutonDebut.setOnClickListener(v -> choisirDebut());
        boutonFin.setOnClickListener(v -> choisirFin());
        boutonEnregistrer.setOnClickListener(v -> valider());
        boutonAnnulerEvenement.setOnClickListener(v -> confirmerAnnulationEvenement());

        afficherDates();
        chargerCategories();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle etat) {
        super.onSaveInstanceState(etat);
        if (debut != null) etat.putString(CLE_DEBUT, Formats.versIso(debut));
        if (fin != null) etat.putString(CLE_FIN, Formats.versIso(fin));
    }

    private boolean modeCreation() {
        return idEvenement == -1;
    }

    // ---------- chargement des données ----------

    private void chargerCategories() {
        ApiClient.api(requireContext()).categories()
                .enqueue(new ApiCallback<List<Categorie>>(requireContext(), getViewLifecycleOwner()) {
                    @Override
                    public void onSucces(List<Categorie> categories) {
                        choixCategories = new ArrayList<>();
                        choixCategories.add(new Categorie(null, getString(R.string.choisir_categorie)));
                        if (categories != null) {
                            choixCategories.addAll(categories);
                        }
                        spinnerCategorie.setAdapter(new ArrayAdapter<>(requireContext(),
                                android.R.layout.simple_spinner_dropdown_item, choixCategories));
                        if (!modeCreation()) {
                            chargerEvenement();
                        }
                    }

                    @Override
                    public void onErreur(String message) {
                        afficherErreur(message);
                    }
                });
    }

    /** Modification : on remplit le formulaire avec l'événement existant. */
    private void chargerEvenement() {
        ApiClient.api(requireContext()).evenement(idEvenement)
                .enqueue(new ApiCallback<Evenement>(requireContext(), getViewLifecycleOwner()) {
                    @Override
                    public void onSucces(Evenement evenement) {
                        if (evenement != null) {
                            remplir(evenement);
                        }
                    }

                    @Override
                    public void onErreur(String message) {
                        afficherErreur(message);
                    }
                });
    }

    private void remplir(Evenement evenement) {
        saisieTitre.setText(evenement.getTitre());
        saisieDescription.setText(evenement.getDescription());
        saisieLieu.setText(evenement.getLieu());
        saisieCapacite.setText(String.valueOf(evenement.getCapacite()));
        debut = Formats.analyser(evenement.getDateDebut());
        fin = Formats.analyser(evenement.getDateFin());
        afficherDates();

        // La catégorie de l'événement est un nom : on retrouve sa position dans la liste
        for (int i = 0; i < choixCategories.size(); i++) {
            if (choixCategories.get(i).getNom().equals(evenement.getCategorie())) {
                spinnerCategorie.setSelection(i);
            }
        }
        // On ne peut annuler qu'un événement encore publié
        boutonAnnulerEvenement.setVisibility(evenement.estPublie() ? View.VISIBLE : View.GONE);
    }

    // ---------- dates ----------

    private void choisirDebut() {
        SelecteurDateHeure.afficher(requireContext(), debut, choisi -> {
            debut = choisi;
            // Pratique : la fin est proposée une heure plus tard si elle n'est pas encore valide
            if (fin == null || !fin.isAfter(debut)) {
                fin = debut.plusHours(1);
            }
            afficherDates();
        });
    }

    private void choisirFin() {
        SelecteurDateHeure.afficher(requireContext(), fin != null ? fin : debut, choisi -> {
            fin = choisi;
            afficherDates();
        });
    }

    private void afficherDates() {
        boutonDebut.setText(debut == null
                ? getString(R.string.choisir_debut)
                : getString(R.string.libelle_debut, Formats.formater(debut)));
        boutonFin.setText(fin == null
                ? getString(R.string.choisir_fin)
                : getString(R.string.libelle_fin, Formats.formater(fin)));
    }

    // ---------- validation côté client (le serveur revérifie tout) ----------

    private void valider() {
        if (choixCategories == null) {
            // Les catégories n'ont pas pu être chargées : on réessaie
            chargerCategories();
            return;
        }
        effacerErreurs();

        String titre = texte(saisieTitre);
        String description = texte(saisieDescription);
        String lieu = texte(saisieLieu);
        Categorie categorie = (Categorie) spinnerCategorie.getSelectedItem();
        boolean valide = true;

        if (titre.isEmpty()) {
            champTitre.setError(getString(R.string.erreur_titre_vide));
            valide = false;
        }
        if (lieu.isEmpty()) {
            champLieu.setError(getString(R.string.erreur_lieu_vide));
            valide = false;
        }
        if (categorie == null || categorie.getId() == null) {
            montrer(erreurCategorie, getString(R.string.erreur_categorie));
            valide = false;
        }
        if (debut == null || fin == null) {
            montrer(erreurDates, getString(R.string.erreur_dates_vides));
            valide = false;
        } else if (!fin.isAfter(debut)) {
            montrer(erreurDates, getString(R.string.erreur_fin_avant_debut));
            valide = false;
        } else if (modeCreation() && !debut.isAfter(LocalDateTime.now())) {
            montrer(erreurDates, getString(R.string.erreur_debut_passe));
            valide = false;
        }

        int capacite = lireCapacite();
        if (capacite < 1 || capacite > CAPACITE_MAX) {
            champCapacite.setError(getString(R.string.erreur_capacite));
            valide = false;
        }
        if (!valide) {
            return;
        }

        envoyer(new EvenementRequete(titre, description, lieu, categorie.getId(),
                Formats.versIso(debut), Formats.versIso(fin), capacite));
    }

    /** Retourne 0 si le champ est vide ou n'est pas un nombre. */
    private int lireCapacite() {
        try {
            return Integer.parseInt(texte(saisieCapacite));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ---------- appels à l'API ----------

    private void envoyer(EvenementRequete requete) {
        enCours(true);
        Call<Void> appel = modeCreation()
                ? ApiClient.api(requireContext()).creerEvenement(requete)
                : ApiClient.api(requireContext()).modifierEvenement(idEvenement, requete);

        appel.enqueue(new ApiCallback<Void>(requireContext(), getViewLifecycleOwner()) {
            @Override
            public void onSucces(Void corps) {
                int message = modeCreation() ? R.string.evenement_cree : R.string.evenement_modifie;
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                terminer();
            }

            @Override
            public void onErreur(String message) {
                enCours(false);
                afficherErreur(message);
            }
        });
    }

    private void confirmerAnnulationEvenement() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.annuler_evenement_titre)
                .setMessage(R.string.annuler_evenement_message)
                .setNegativeButton(R.string.non, null)
                .setPositiveButton(R.string.oui_annuler_evenement, (dialogue, bouton) -> annulerEvenement())
                .show();
    }

    /** Côté serveur, toutes les inscriptions actives passent à ANNULEE dans une seule transaction (R5). */
    private void annulerEvenement() {
        enCours(true);
        ApiClient.api(requireContext()).annulerEvenement(idEvenement)
                .enqueue(new ApiCallback<Void>(requireContext(), getViewLifecycleOwner()) {
                    @Override
                    public void onSucces(Void corps) {
                        Toast.makeText(requireContext(), R.string.evenement_annule, Toast.LENGTH_SHORT).show();
                        terminer();
                    }

                    @Override
                    public void onErreur(String message) {
                        enCours(false);
                        afficherErreur(message);
                    }
                });
    }

    /** Création : retour à « Mes événements ». Modification : on ferme l'écran. */
    private void terminer() {
        if (modeCreation()) {
            ((MainActivity) requireActivity()).afficherOnglet(R.id.nav_mes_evenements);
        } else {
            requireActivity().finish();
        }
    }

    // ---------- affichage ----------

    private String texte(TextInputEditText saisie) {
        return saisie.getText() == null ? "" : saisie.getText().toString().trim();
    }

    private void montrer(TextView vue, String message) {
        vue.setText(message);
        vue.setVisibility(View.VISIBLE);
    }

    private void effacerErreurs() {
        champTitre.setError(null);
        champLieu.setError(null);
        champCapacite.setError(null);
        erreurCategorie.setVisibility(View.GONE);
        erreurDates.setVisibility(View.GONE);
        messageErreur.setVisibility(View.GONE);
    }

    private void enCours(boolean actif) {
        chargement.setVisibility(actif ? View.VISIBLE : View.GONE);
        boutonEnregistrer.setEnabled(!actif);
        boutonAnnulerEvenement.setEnabled(!actif);
        if (actif) {
            messageErreur.setVisibility(View.GONE);
        }
    }

    private void afficherErreur(String message) {
        montrer(messageErreur, message);
    }
}
