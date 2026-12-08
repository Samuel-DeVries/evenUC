package ca.collegeuniversel.evenuc.api;

/** Format uniforme des erreurs de l'API : {statut, message, horodatage}. */
public class ErreurApi {

    private int statut;
    private String message;
    private String horodatage;

    public int getStatut() {
        return statut;
    }

    public String getMessage() {
        return message;
    }

    public String getHorodatage() {
        return horodatage;
    }
}
