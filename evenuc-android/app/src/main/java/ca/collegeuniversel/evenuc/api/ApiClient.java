package ca.collegeuniversel.evenuc.api;

import android.content.Context;

import java.util.concurrent.TimeUnit;

import ca.collegeuniversel.evenuc.session.SessionManager;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Crée (une seule fois) le client Retrofit qui parle à l'API Spring Boot. */
public final class ApiClient {

    /** 10.0.2.2 = l'ordinateur hôte, vu depuis l'émulateur Android. */
    private static final String URL_BASE = "http://10.0.2.2:8080/";

    private static EvenUcApi api;

    private ApiClient() {
    }

    public static synchronized EvenUcApi api(Context contexte) {
        if (api == null) {
            SessionManager session = new SessionManager(contexte);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .addInterceptor(chaine -> {
                        Request requete = chaine.request();
                        String token = session.getToken();
                        // Le jeton est ajouté partout sauf sur /api/auth/* (un vieux jeton ne doit pas bloquer la connexion)
                        boolean routeAuth = requete.url().encodedPath().startsWith("/api/auth/");
                        if (token != null && !routeAuth) {
                            requete = requete.newBuilder()
                                    .header("Authorization", "Bearer " + token)
                                    .build();
                        }
                        return chaine.proceed(requete);
                    })
                    .build();

            api = new Retrofit.Builder()
                    .baseUrl(URL_BASE)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(EvenUcApi.class);
        }
        return api;
    }
}
