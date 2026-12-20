package ca.collegeuniversel.evenuc.api;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;

import com.google.gson.Gson;

import java.io.IOException;

import ca.collegeuniversel.evenuc.MainActivity;
import ca.collegeuniversel.evenuc.R;
import ca.collegeuniversel.evenuc.session.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Callback Retrofit commun à tous les appels. Il sépare quatre cas :
 * - réponse 2xx          -> onSucces
 * - erreur HTTP (4xx/5xx) -> onErreur avec le « message » du serveur
 * - panne réseau          -> onErreur avec « Impossible de joindre le serveur »
 * - réponse illisible     -> onErreur avec « Réponse inattendue du serveur » (JSON différent de ce que l'app attend)
 * Un 401 avec un jeton enregistré = jeton expiré : on déconnecte et on retourne à l'écran de connexion.
 * Rien n'est appelé si l'écran a été détruit entre-temps (pas de plantage).
 */
public abstract class ApiCallback<T> implements Callback<T> {

    private final Context contexte;
    private final Lifecycle cycleDeVie;
    private final boolean routeProtegee;

    /** Pour les appels qui exigent une session. */
    public ApiCallback(Context contexte, LifecycleOwner proprietaire) {
        this(contexte, proprietaire, true);
    }

    /**
     * @param routeProtegee faux pour connexion/inscription : un 401 y veut dire « mauvais identifiants ».
     */
    public ApiCallback(Context contexte, LifecycleOwner proprietaire, boolean routeProtegee) {
        this.contexte = contexte.getApplicationContext();
        this.cycleDeVie = proprietaire.getLifecycle();
        this.routeProtegee = routeProtegee;
    }

    /** Le serveur a répondu 2xx. */
    public abstract void onSucces(T corps);

    /** Erreur HTTP ou panne réseau. Le message est prêt à être affiché. */
    public abstract void onErreur(String message);

    @Override
    public void onResponse(Call<T> appel, Response<T> reponse) {
        if (ecranDetruit()) {
            return;
        }
        if (reponse.isSuccessful()) {
            onSucces(reponse.body());
            return;
        }
        int code = reponse.code();
        if (code == 401 && routeProtegee && new SessionManager(contexte).estConnecte()) {
            sessionExpiree();
            return;
        }
        onErreur(extraireMessage(reponse, code));
    }

    @Override
    public void onFailure(Call<T> appel, Throwable erreur) {
        if (ecranDetruit() || appel.isCanceled()) {
            return;
        }
        // Trace dans Logcat (filtre tag:EvenUC) : montre la vraie cause de la panne
        Log.e("EvenUC", "Échec de l'appel " + appel.request().url(), erreur);
        if (erreur instanceof IOException) {
            onErreur(contexte.getString(R.string.erreur_reseau));
        } else {
            onErreur(contexte.getString(R.string.erreur_reponse));
        }
    }

    private boolean ecranDetruit() {
        return cycleDeVie.getCurrentState() == Lifecycle.State.DESTROYED;
    }

    private void sessionExpiree() {
        new SessionManager(contexte).fermer();
        Intent intention = new Intent(contexte, MainActivity.class);
        intention.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intention.putExtra(MainActivity.EXTRA_SESSION_EXPIREE, true);
        contexte.startActivity(intention);
    }

    private String extraireMessage(Response<T> reponse, int code) {
        try {
            if (reponse.errorBody() != null) {
                ErreurApi erreur = new Gson().fromJson(reponse.errorBody().string(), ErreurApi.class);
                if (erreur != null && erreur.getMessage() != null && !erreur.getMessage().trim().isEmpty()) {
                    return erreur.getMessage();
                }
            }
        } catch (Exception e) {
            // Corps absent ou illisible : on retombe sur un message générique selon le code.
        }
        return contexte.getString(messageGenerique(code));
    }

    private int messageGenerique(int code) {
        if (code == 400) return R.string.erreur_400;
        if (code == 401) return R.string.erreur_401;
        if (code == 403) return R.string.erreur_403;
        if (code == 404) return R.string.erreur_404;
        if (code == 409) return R.string.erreur_409;
        if (code >= 500) return R.string.erreur_serveur;
        return R.string.erreur_inconnue;
    }
}
