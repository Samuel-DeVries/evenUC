package ca.collegeuniversel.evenuc.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.model.Inscription;
import ca.collegeuniversel.evenuc.util.Formats;
import ca.collegeuniversel.evenuc.util.StatutUi;

/** « Mes inscriptions » : une carte par inscription, avec un badge de statut coloré. */
public class InscriptionAdapter extends RecyclerView.Adapter<InscriptionAdapter.Vue> {

    public interface Ecouteur {
        void onOuvrir(Inscription inscription);

        void onAnnuler(Inscription inscription);
    }

    private final List<Inscription> inscriptions = new ArrayList<>();
    private final Ecouteur ecouteur;

    public InscriptionAdapter(Ecouteur ecouteur) {
        this.ecouteur = ecouteur;
    }

    public void remplacer(List<Inscription> nouvelles) {
        inscriptions.clear();
        if (nouvelles != null) {
            inscriptions.addAll(nouvelles);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vue onCreateViewHolder(@NonNull ViewGroup parent, int typeVue) {
        View vue = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inscription, parent, false);
        return new Vue(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull Vue vue, int position) {
        Inscription inscription = inscriptions.get(position);
        Evenement evenement = inscription.getEvenement();
        Context contexte = vue.itemView.getContext();

        if (evenement != null) {
            vue.titre.setText(evenement.getTitre());
            vue.date.setText(Formats.dateHeure(evenement.getDateDebut()));
            vue.lieu.setText(evenement.getLieu());
        }

        vue.statut.setText(StatutUi.libelle(contexte, inscription.getStatut()));
        vue.statut.getBackground().mutate().setTint(StatutUi.couleur(contexte, inscription.getStatut()));

        vue.boutonAnnuler.setVisibility(inscription.peutEtreAnnulee() ? View.VISIBLE : View.GONE);
        vue.boutonAnnuler.setOnClickListener(v -> ecouteur.onAnnuler(inscription));
        vue.itemView.setOnClickListener(v -> ecouteur.onOuvrir(inscription));
    }

    @Override
    public int getItemCount() {
        return inscriptions.size();
    }

    static class Vue extends RecyclerView.ViewHolder {
        final TextView titre;
        final TextView date;
        final TextView lieu;
        final TextView statut;
        final Button boutonAnnuler;

        Vue(@NonNull View vue) {
            super(vue);
            titre = vue.findViewById(R.id.inscription_titre);
            date = vue.findViewById(R.id.inscription_date);
            lieu = vue.findViewById(R.id.inscription_lieu);
            statut = vue.findViewById(R.id.inscription_statut);
            boutonAnnuler = vue.findViewById(R.id.bouton_annuler);
        }
    }
}
