package fr.urn.mastersime.mealplanner.model;

// Donnée reçue invalide : son message est renvoyé au client avec un statut 400
public class InvalidDataException extends RuntimeException {

    public InvalidDataException(String message) {
        super(message);
    }
}
