package ca.collegeuniversel.evenuc.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import ca.collegeuniversel.evenuc.DetailEvenementActivity;
import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.api.ApiCallback;
import ca.collegeuniversel.evenuc.api.ApiClient;
import ca.collegeuniversel.evenuc.model.Inscription;
import ca.collegeuniversel.evenuc.model.StatutRequete;

/** Écran « Mes inscriptions » (étudiant) : le statut de chaque demande, avec possibilité d'annuler. */
public class MesInscriptionsFragment extends Fragment {

    private ProgressBar chargement;
    private TextView messageVide;
    private InscriptionAdapter adaptateur;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup conteneur,
                             @Nullable Bundle etat) {
        return inflater.inflate(R.layout.fragment_mes_inscriptions, conteneur, false);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        super.onViewCreated(vue, etat);
        chargement = vue.findViewById(R.id.chargement);
        messageVide = vue.findViewById(R.id.message_vide);
        RecyclerView liste = vue.findViewById(R.id.liste);

        adaptateur = new InscriptionAdapter(new InscriptionAdapter.Ecouteur() {
            @Override
            public void onOuvrir(Inscription inscription) {
                // On n'envoie que l'id : l'écran de détail redemande l'événement au serveur.
                Intent intention = new Intent(requireContext(), DetailEvenementActivity.class);
                intention.putExtra(DetailEvenementActivity.EXTRA_ID, inscription.getEvenementId());
                startActivity(intention);
            }

            @Override
            public void onAnnuler(Inscription inscription) {
                confirmerAnnulation(inscription);
            }
        });
        liste.setLayoutManager(new LinearLayoutManager(requireContext()));
        liste.setAdapter(adaptateur);
    }

    /** Rafraîchit à chaque retour sur l'écran : l'organisateur a pu confirmer ou refuser entre-temps. */
    @Override
    public void onResume() {
        super.onResume();
        charger();
    }

    private void charger() {
        chargement.setVisibility(View.VISIBLE);
        messageVide.setVisibility(View.GONE);
        ApiClient.api(requireContext()).mesInscriptions()
                .enqueue(new ApiCallback<List<Inscription>>(requireContext(), getViewLifecycleOwner()) {
                    @Override
                    public void onSucces(List<Inscription> inscriptions) {
                        chargement.setVisibility(View.GONE);
                        adaptateur.remplacer(inscriptions);
                        if (inscriptions == null || inscriptions.isEmpty()) {
                            messageVide.setText(R.string.aucune_inscription);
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

    private void confirmerAnnulation(Inscription inscription) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.annuler_inscription_titre)
                .setMessage(R.string.annuler_inscription_message)
                .setNegativeButton(R.string.non, null)
                .setPositiveButton(R.string.oui_annuler, (dialogue, bouton) -> annuler(inscription))
                .show();
    }

    private void annuler(Inscription inscription) {
        ApiClient.api(requireContext())
                .changerStatut(inscription.getId(), new StatutRequete(Inscription.ANNULEE))
                .enqueue(new ApiCallback<Void>(requireContext(), getViewLifecycleOwner()) {
                    @Override
                    public void onSucces(Void corps) {
                        Toast.makeText(requireContext(), R.string.inscription_annulee, Toast.LENGTH_SHORT).show();
                        charger();
                    }

                    @Override
                    public void onErreur(String message) {
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                    }
                });
    }
}
