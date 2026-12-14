package ca.collegeuniversel.evenuc.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import ca.collegeuniversel.evenuc.MainActivity;
import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.api.ApiCallback;
import ca.collegeuniversel.evenuc.api.ApiClient;
import ca.collegeuniversel.evenuc.model.Utilisateur;
import ca.collegeuniversel.evenuc.session.SessionManager;

/** Profil : nom, courriel et rôle (GET /api/moi), avec le bouton de déconnexion. */
public class ProfilFragment extends Fragment {

    private TextView nom;
    private TextView courriel;
    private TextView role;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup conteneur,
                             @Nullable Bundle etat) {
        return inflater.inflate(R.layout.fragment_profil, conteneur, false);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        super.onViewCreated(vue, etat);
        nom = vue.findViewById(R.id.profil_nom);
        courriel = vue.findViewById(R.id.profil_courriel);
        role = vue.findViewById(R.id.profil_role);
        Button boutonDeconnexion = vue.findViewById(R.id.bouton_deconnexion);

        // Ce qu'on connaît déjà s'affiche tout de suite; le reste vient de l'API
        SessionManager session = new SessionManager(requireContext());
        nom.setText(session.getNom());
        role.setText(libelleRole(session.getRole()));

        boutonDeconnexion.setOnClickListener(v -> {
            // Se déconnecter = effacer le jeton, puis reconstruire les onglets « visiteur »
            session.fermer();
            ((MainActivity) requireActivity()).rafraichirNavigation();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        ApiClient.api(requireContext()).moi()
                .enqueue(new ApiCallback<Utilisateur>(requireContext(), getViewLifecycleOwner()) {
                    @Override
                    public void onSucces(Utilisateur utilisateur) {
                        if (utilisateur == null) {
                            return;
                        }
                        nom.setText(utilisateur.getNom());
                        courriel.setText(utilisateur.getCourriel());
                        role.setText(libelleRole(utilisateur.getRole()));
                    }

                    @Override
                    public void onErreur(String message) {
                        courriel.setText(message);
                    }
                });
    }

    private int libelleRole(String codeRole) {
        return SessionManager.ROLE_ORGANISATEUR.equals(codeRole)
                ? R.string.role_organisateur : R.string.role_etudiant;
    }
}
