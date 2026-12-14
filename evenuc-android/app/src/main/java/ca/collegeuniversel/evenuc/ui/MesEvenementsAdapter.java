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
import ca.collegeuniversel.evenuc.util.Formats;
import ca.collegeuniversel.evenuc.util.StatutUi;

/** « Mes événements » (organisateur) : statut de l'événement et nombre de confirmés (ex. « 28 / 40 confirmés »). */
public class MesEvenementsAdapter extends RecyclerView.Adapter<MesEvenementsAdapter.Vue> {

    public interface Ecouteur {
        void onVoirInscrits(Evenement evenement);

        void onModifier(Evenement evenement);
    }

    private final List<Evenement> evenements = new ArrayList<>();
    private final Ecouteur ecouteur;

    public MesEvenementsAdapter(Ecouteur ecouteur) {
        this.ecouteur = ecouteur;
    }

    public void remplacer(List<Evenement> nouveaux) {
        evenements.clear();
        if (nouveaux != null) {
            evenements.addAll(nouveaux);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Vue onCreateViewHolder(@NonNull ViewGroup parent, int typeVue) {
        View vue = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mes_evenement, parent, false);
        return new Vue(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull Vue vue, int position) {
        Evenement evenement = evenements.get(position);
        Context contexte = vue.itemView.getContext();

        vue.titre.setText(evenement.getTitre());
        vue.date.setText(Formats.dateHeure(evenement.getDateDebut()));
        vue.lieu.setText(evenement.getLieu());
        vue.confirmes.setText(contexte.getString(R.string.confirmes_sur_capacite,
                evenement.getPlacesOccupees(), evenement.getCapacite()));

        vue.statut.setText(StatutUi.libelleEvenement(contexte, evenement.getStatut()));
        vue.statut.getBackground().mutate().setTint(StatutUi.couleurEvenement(contexte, evenement.getStatut()));

        vue.boutonInscrits.setOnClickListener(v -> ecouteur.onVoirInscrits(evenement));
        vue.boutonModifier.setOnClickListener(v -> ecouteur.onModifier(evenement));
        vue.itemView.setOnClickListener(v -> ecouteur.onVoirInscrits(evenement));
    }

    @Override
    public int getItemCount() {
        return evenements.size();
    }

    static class Vue extends RecyclerView.ViewHolder {
        final TextView titre;
        final TextView date;
        final TextView lieu;
        final TextView confirmes;
        final TextView statut;
        final Button boutonInscrits;
        final Button boutonModifier;

        Vue(@NonNull View vue) {
            super(vue);
            titre = vue.findViewById(R.id.mes_titre);
            date = vue.findViewById(R.id.mes_date);
            lieu = vue.findViewById(R.id.mes_lieu);
            confirmes = vue.findViewById(R.id.mes_confirmes);
            statut = vue.findViewById(R.id.mes_statut);
            boutonInscrits = vue.findViewById(R.id.bouton_inscrits);
            boutonModifier = vue.findViewById(R.id.bouton_modifier);
        }
    }
}
