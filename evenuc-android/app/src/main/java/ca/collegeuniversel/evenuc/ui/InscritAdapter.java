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
import java.util.Collections;
import java.util.List;

import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.model.Inscription;
import ca.collegeuniversel.evenuc.util.StatutUi;

/**
 * Liste des inscrits d'un événement (organisateur). Les boutons dépendent du statut :
 * EN_ATTENTE : Confirmer / Refuser   |   CONFIRMEE : Présent / Absent.
 * Le serveur refuse de toute façon une transition non permise.
 */
public class InscritAdapter extends RecyclerView.Adapter<InscritAdapter.Vue> {

    public interface Ecouteur {
        void onChangerStatut(Inscription inscription, String nouveauStatut);
    }

    /** Un bouton d'action : son texte et le statut qu'il demande. */
    private static final class Action {
        final int libelle;
        final String nouveauStatut;

        Action(int libelle, String nouveauStatut) {
            this.libelle = libelle;
            this.nouveauStatut = nouveauStatut;
        }
    }

    private final List<Inscription> inscriptions = new ArrayList<>();
    private final Ecouteur ecouteur;

    public InscritAdapter(Ecouteur ecouteur) {
        this.ecouteur = ecouteur;
    }

    public void remplacer(List<Inscription> nouvelles) {
        inscriptions.clear();
        if (nouvelles != null) {
            inscriptions.addAll(nouvelles);
        }
        notifyDataSetChanged();
    }

    /** C'est ici qu'on décide quels boutons montrer pour chaque statut. */
    private static List<Action> actionsPour(String statut) {
        if (Inscription.EN_ATTENTE.equals(statut)) {
            List<Action> actions = new ArrayList<>();
            actions.add(new Action(R.string.action_confirmer, Inscription.CONFIRMEE));
            actions.add(new Action(R.string.action_refuser, Inscription.REFUSEE));
            return actions;
        }
        if (Inscription.CONFIRMEE.equals(statut)) {
            List<Action> actions = new ArrayList<>();
            actions.add(new Action(R.string.action_present, Inscription.PRESENT));
            actions.add(new Action(R.string.action_absent, Inscription.ABSENT));
            return actions;
        }
        return Collections.emptyList();
    }

    @NonNull
    @Override
    public Vue onCreateViewHolder(@NonNull ViewGroup parent, int typeVue) {
        View vue = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inscrit, parent, false);
        return new Vue(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull Vue vue, int position) {
        Inscription inscription = inscriptions.get(position);
        Context contexte = vue.itemView.getContext();

        // L'API envoie seulement le nom de l'étudiant (pas son courriel) : on cache la ligne du courriel.
        String nomEtudiant = inscription.getEtudiantNom();
        vue.nom.setText(nomEtudiant != null ? nomEtudiant : contexte.getString(R.string.valeur_absente));
        vue.courriel.setVisibility(View.GONE);

        vue.statut.setText(StatutUi.libelle(contexte, inscription.getStatut()));
        vue.statut.getBackground().mutate().setTint(StatutUi.couleur(contexte, inscription.getStatut()));

        List<Action> actions = actionsPour(inscription.getStatut());
        vue.ligneActions.setVisibility(actions.isEmpty() ? View.GONE : View.VISIBLE);
        configurerBouton(vue.action1, actions, 0, inscription);
        configurerBouton(vue.action2, actions, 1, inscription);
    }

    private void configurerBouton(Button bouton, List<Action> actions, int index, Inscription inscription) {
        if (index >= actions.size()) {
            bouton.setVisibility(View.GONE);
            return;
        }
        Action action = actions.get(index);
        bouton.setVisibility(View.VISIBLE);
        bouton.setText(action.libelle);
        bouton.setOnClickListener(v -> ecouteur.onChangerStatut(inscription, action.nouveauStatut));
    }

    @Override
    public int getItemCount() {
        return inscriptions.size();
    }

    static class Vue extends RecyclerView.ViewHolder {
        final TextView nom;
        final TextView courriel;
        final TextView statut;
        final View ligneActions;
        final Button action1;
        final Button action2;

        Vue(@NonNull View vue) {
            super(vue);
            nom = vue.findViewById(R.id.inscrit_nom);
            courriel = vue.findViewById(R.id.inscrit_courriel);
            statut = vue.findViewById(R.id.inscrit_statut);
            ligneActions = vue.findViewById(R.id.ligne_actions);
            action1 = vue.findViewById(R.id.bouton_action_1);
            action2 = vue.findViewById(R.id.bouton_action_2);
        }
    }
}
