package ca.collegeuniversel.evenuc;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import ca.collegeuniversel.evenuc.ui.FormulaireEvenementFragment;
import ca.collegeuniversel.evenuc.util.Fenetre;

/** Modification d'un événement : une barre en haut et le formulaire (id de l'événement dans EXTRA_ID). */
public class FormulaireEvenementActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "evenement_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_formulaire_evenement);
        Fenetre.ajusterAuxBarres(findViewById(R.id.racine), true);

        MaterialToolbar barre = findViewById(R.id.barre);
        setSupportActionBar(barre);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Après une rotation, le FragmentManager remet lui-même le fragment en place
        if (savedInstanceState == null) {
            int idEvenement = getIntent().getIntExtra(EXTRA_ID, -1);
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.conteneur_formulaire, FormulaireEvenementFragment.pourModification(idEvenement))
                    .commit();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
