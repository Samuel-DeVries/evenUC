package ca.collegeuniversel.evenuc.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.util.Formats;

/** Affiche la liste des événements sous forme de cartes (titre, date, lieu, catégorie, places). */
public class EvenementAdapter extends RecyclerView.Adapter<EvenementAdapter.Vue> {

    public interface OnEvenementClic {
        void onClic(Evenement evenement);
    }

    private final List<Evenement> evenements = new ArrayList<>();
    private final OnEvenementClic ecouteur;

    public EvenementAdapter(OnEvenementClic ecouteur) {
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
        View vue = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_evenement, parent, false);
        return new Vue(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull Vue vue, int position) {
        Evenement evenement = evenements.get(position);
        Context contexte = vue.itemView.getContext();

        vue.titre.setText(evenement.getTitre());
        vue.date.setText(Formats.dateHeure(evenement.getDateDebut()));
        vue.lieu.setText(evenement.getLieu());
        vue.categorie.setText(evenement.getCategorie());

        // Badge : « COMPLET » en rouge, sinon le nombre de places en vert
        int restantes = evenement.getPlacesRestantes();
        int couleur;
        if (evenement.estComplet()) {
            vue.places.setText(R.string.complet);
            couleur = R.color.statut_refusee;
        } else {
            vue.places.setText(contexte.getResources().getQuantityString(R.plurals.places_restantes, restantes, restantes));
            couleur = R.color.statut_confirmee;
        }
        vue.places.getBackground().mutate().setTint(ContextCompat.getColor(contexte, couleur));

        vue.itemView.setOnClickListener(v -> ecouteur.onClic(evenement));
    }

    @Override
    public int getItemCount() {
        return evenements.size();
    }

    static class Vue extends RecyclerView.ViewHolder {
        final TextView titre;
        final TextView date;
        final TextView lieu;
        final TextView categorie;
        final TextView places;

        Vue(@NonNull View vue) {
            super(vue);
            titre = vue.findViewById(R.id.item_titre);
            date = vue.findViewById(R.id.item_date);
            lieu = vue.findViewById(R.id.item_lieu);
            categorie = vue.findViewById(R.id.item_categorie);
            places = vue.findViewById(R.id.item_places);
        }
    }
}
