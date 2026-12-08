package ca.collegeuniversel.evenuc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import ca.collegeuniversel.evenuc.DetailEvenementActivity;
import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.api.ApiCallback;
import ca.collegeuniversel.evenuc.api.ApiClient;
import ca.collegeuniversel.evenuc.model.Categorie;
import ca.collegeuniversel.evenuc.model.Evenement;
import retrofit2.Call;

/** Liste des événements à venir, filtrable par catégorie et par mot-clé. Publique (aucune connexion requise). */
public class EvenementsFragment extends Fragment {

    private Spinner spinnerCategories;
    private TextInputEditText saisieRecherche;
    private ProgressBar chargement;
    private TextView messageVide;
    private EvenementAdapter adaptateur;

    private boolean categoriesChargees = false;
    private Integer categorieChoisie = null;            // null = toutes les catégories
    private Call<List<Evenement>> appelEvenements;      // pour annuler l'appel précédent

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup conteneur,
                             @Nullable Bundle etat) {
        return inflater.inflate(R.layout.fragment_evenements, conteneur, false);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        super.onViewCreated(vue, etat);
        spinnerCategories = vue.findViewById(R.id.spinner_categories);
        saisieRecherche = vue.findViewById(R.id.saisie_recherche);
        chargement = vue.findViewById(R.id.chargement);
        messageVide = vue.findViewById(R.id.message_vide);
        RecyclerView liste = vue.findViewById(R.id.liste);

        // Un clic sur une carte ouvre l'écran Détail avec l'id de l'événement en extra
        adaptateur = new EvenementAdapter(evenement -> {
            Intent intention = new Intent(requireContext(), DetailEvenementActivity.class);
            intention.putExtra(DetailEvenementActivity.EXTRA_ID, evenement.getId());
            startActivity(intention);
        });
        liste.setLayoutManager(new LinearLayoutManager(requireContext()));
        liste.setAdapter(adaptateur);

        saisieRecherche.setOnEditorActionListener((v, actionId, cle) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                chargerEvenements();
                return true;
            }
            return false;
        });
    }

    /** On rafraîchit à chaque retour sur l'écran (ex. après une inscription faite dans le Détail). */
    @Override
    public void onResume() {
        super.onResume();
        if (categoriesChargees) {
            chargerEvenements();
        } else {
            chargerCategories();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (appelEvenements != null) {
            appelEvenements.cancel();
        }
    }

    private void chargerCategories() {
        ApiClient.api(requireContext()).categories()
                .enqueue(new ApiCallback<List<Categorie>>(requireContext(), getViewLifecycleOwner()) {
                    @Override
                    public void onSucces(List<Categorie> categories) {
                        List<Categorie> choix = new ArrayList<>();
                        choix.add(new Categorie(null, getString(R.string.toutes_categories)));
                        if (categories != null) {
                            choix.addAll(categories);
                        }
                        spinnerCategories.setAdapter(new ArrayAdapter<>(requireContext(),
                                android.R.layout.simple_spinner_dropdown_item, choix));
                        // Sans ceci, le Spinner déclencherait un premier choix automatique
                        spinnerCategories.setSelection(0, false);
                        spinnerCategories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> parent, View vue, int position, long id) {
                                categorieChoisie = choix.get(position).getId();
                                chargerEvenements();
                            }

                            @Override
                            public void onNothingSelected(AdapterView<?> parent) {
                            }
                        });
                        categoriesChargees = true;
                        chargerEvenements();
                    }

                    @Override
                    public void onErreur(String message) {
                        // Les catégories sont facultatives : on affiche quand même les événements
                        chargerEvenements();
                    }
                });
    }

    private void chargerEvenements() {
        if (appelEvenements != null) {
            appelEvenements.cancel();
        }
        chargement.setVisibility(View.VISIBLE);
        messageVide.setVisibility(View.GONE);

        String recherche = saisieRecherche.getText() == null ? "" : saisieRecherche.getText().toString().trim();
        appelEvenements = ApiClient.api(requireContext())
                .evenements(categorieChoisie, recherche.isEmpty() ? null : recherche);
        appelEvenements.enqueue(new ApiCallback<List<Evenement>>(requireContext(), getViewLifecycleOwner()) {
            @Override
            public void onSucces(List<Evenement> evenements) {
                chargement.setVisibility(View.GONE);
                adaptateur.remplacer(evenements);
                if (evenements == null || evenements.isEmpty()) {
                    messageVide.setText(R.string.aucun_evenement);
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
}
