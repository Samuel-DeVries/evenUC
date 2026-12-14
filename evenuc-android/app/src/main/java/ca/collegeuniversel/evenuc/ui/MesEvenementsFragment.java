package ca.collegeuniversel.evenuc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import ca.collegeuniversel.evenuc.FormulaireEvenementActivity;
import ca.collegeuniversel.evenuc.GestionInscritsActivity;
import ca.collegeuniversel.evenuc.MainActivity;
import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.api.ApiCallback;
import ca.collegeuniversel.evenuc.api.ApiClient;
import ca.collegeuniversel.evenuc.model.Evenement;

/** Écran « Mes événements » (organisateur) : ses événements, avec accès aux inscrits et à la modification. */
public class MesEvenementsFragment extends Fragment {

    private ProgressBar chargement;
    private TextView messageVide;
    private MesEvenementsAdapter adaptateur;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup conteneur,
                             @Nullable Bundle etat) {
        return inflater.inflate(R.layout.fragment_mes_evenements, conteneur, false);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        super.onViewCreated(vue, etat);
        chargement = vue.findViewById(R.id.chargement);
        messageVide = vue.findViewById(R.id.message_vide);
        RecyclerView liste = vue.findViewById(R.id.liste);
        FloatingActionButton boutonNouveau = vue.findViewById(R.id.bouton_nouveau);

        adaptateur = new MesEvenementsAdapter(new MesEvenementsAdapter.Ecouteur() {
            @Override
            public void onVoirInscrits(Evenement evenement) {
                Intent intention = new Intent(requireContext(), GestionInscritsActivity.class);
                intention.putExtra(GestionInscritsActivity.EXTRA_ID, evenement.getId());
                startActivity(intention);
            }

            @Override
            public void onModifier(Evenement evenement) {
                Intent intention = new Intent(requireContext(), FormulaireEvenementActivity.class);
                intention.putExtra(FormulaireEvenementActivity.EXTRA_ID, evenement.getId());
                startActivity(intention);
            }
        });
        liste.setLayoutManager(new LinearLayoutManager(requireContext()));
        liste.setAdapter(adaptateur);

        // Le bouton « + » mène à l'onglet « Créer »
        boutonNouveau.setOnClickListener(v -> ((MainActivity) requireActivity()).afficherOnglet(R.id.nav_creer));
    }

    /** Rafraîchit à chaque retour : un événement a pu être modifié, annulé, ou avoir de nouveaux confirmés. */
    @Override
    public void onResume() {
        super.onResume();
        charger();
    }

    private void charger() {
        chargement.setVisibility(View.VISIBLE);
        messageVide.setVisibility(View.GONE);
        ApiClient.api(requireContext()).mesEvenements()
                .enqueue(new ApiCallback<List<Evenement>>(requireContext(), getViewLifecycleOwner()) {
                    @Override
                    public void onSucces(List<Evenement> evenements) {
                        chargement.setVisibility(View.GONE);
                        adaptateur.remplacer(evenements);
                        if (evenements == null || evenements.isEmpty()) {
                            messageVide.setText(R.string.aucun_evenement_organisateur);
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
