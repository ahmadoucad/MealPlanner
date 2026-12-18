package fr.urn.mastersime.mealplanner.resource;

import fr.urn.mastersime.mealplanner.model.InvalidDataException;

// Conversion des paramètres numériques reçus dans l'URL ou un formulaire
public final class Params {

    private Params() {
    }

    // null si absent, entier > 0 sinon (InvalidDataException si invalide)
    public static Integer positiveInt(String name, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            int number = Integer.parseInt(value.trim());
            if (number <= 0) {
                throw new InvalidDataException(name + " must be greater than 0");
            }
            return number;
        } catch (NumberFormatException e) {
            throw new InvalidDataException(name + " must be an integer");
        }
    }
}
