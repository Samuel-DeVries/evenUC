package ca.collegeuniversel.evenuc.api;

import java.util.List;

import ca.collegeuniversel.evenuc.model.Categorie;
import ca.collegeuniversel.evenuc.model.CompteRequete;
import ca.collegeuniversel.evenuc.model.ConnexionReponse;
import ca.collegeuniversel.evenuc.model.ConnexionRequete;
import ca.collegeuniversel.evenuc.model.Evenement;
import ca.collegeuniversel.evenuc.model.EvenementRequete;
import ca.collegeuniversel.evenuc.model.Inscription;
import ca.collegeuniversel.evenuc.model.StatutRequete;
import ca.collegeuniversel.evenuc.model.Utilisateur;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/** Les 15 routes de l'API REST (section 6 de l'énoncé). Retrofit génère l'implémentation. */
public interface EvenUcApi {

    // --- Authentification (publiques) ---
    @POST("api/auth/inscription")
    Call<Void> creerCompte(@Body CompteRequete corps);

    @POST("api/auth/connexion")
    Call<ConnexionReponse> connexion(@Body ConnexionRequete corps);

    // --- Profil ---
    @GET("api/moi")
    Call<Utilisateur> moi();

    // --- Consultation (publiques) ---
    @GET("api/categories")
    Call<List<Categorie>> categories();

    /** categorie et recherche sont optionnels : un paramètre null n'est pas envoyé. */
    @GET("api/evenements")
    Call<List<Evenement>> evenements(@Query("categorie") Integer categorie,
                                     @Query("recherche") String recherche);

    @GET("api/evenements/{id}")
    Call<Evenement> evenement(@Path("id") int id);

    // --- Organisateur ---
    @POST("api/evenements")
    Call<Void> creerEvenement(@Body EvenementRequete corps);

    @PUT("api/evenements/{id}")
    Call<Void> modifierEvenement(@Path("id") int id, @Body EvenementRequete corps);

    @PATCH("api/evenements/{id}/annuler")
    Call<Void> annulerEvenement(@Path("id") int id);

    @DELETE("api/evenements/{id}")
    Call<Void> supprimerEvenement(@Path("id") int id);

    @GET("api/organisateur/evenements")
    Call<List<Evenement>> mesEvenements();

    @GET("api/evenements/{id}/inscriptions")
    Call<List<Inscription>> inscritsDeLEvenement(@Path("id") int id);

    // --- Étudiant ---
    @POST("api/evenements/{id}/inscriptions")
    Call<Void> demanderInscription(@Path("id") int idEvenement);

    @GET("api/moi/inscriptions")
    Call<List<Inscription>> mesInscriptions();

    // --- Changement de statut (confirmer, refuser, annuler, présent, absent) ---
    @PATCH("api/inscriptions/{id}/statut")
    Call<Void> changerStatut(@Path("id") int idInscription, @Body StatutRequete corps);
}
