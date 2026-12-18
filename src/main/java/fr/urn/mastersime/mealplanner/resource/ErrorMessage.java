package fr.urn.mastersime.mealplanner.resource;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// Corps JSON des réponses d'erreur : { "status": 404, "message": "..." }
public class ErrorMessage {

    private int status;
    private String message;

    // Constructeur par défaut (JSON-B)
    public ErrorMessage() {
    }

    public ErrorMessage(int status, String message) {
        this.status = status;
        this.message = message;
    }

    // Construit une réponse d'erreur JSON avec le statut donné
    public static Response response(Response.Status status, String message) {
        return Response.status(status)
                .entity(new ErrorMessage(status.getStatusCode(), message))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    // Getters / setters
    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
