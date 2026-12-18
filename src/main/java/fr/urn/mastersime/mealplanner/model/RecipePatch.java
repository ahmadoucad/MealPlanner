package fr.urn.mastersime.mealplanner.model;

// Corps d'une requête PATCH : seuls les champs présents (non null) sont modifiés
public class RecipePatch {

    private Integer rating;
    private Boolean favorite;

    // Constructeur par défaut (JSON-B)
    public RecipePatch() {
    }

    // Vérifie qu'au moins un champ est présent et que la note est valide
    public void validate() {
        if (rating == null && favorite == null) {
            throw new InvalidDataException("Body must contain 'rating' and/or 'favorite'");
        }
        Recipe.validateRating(rating);
    }

    // Applique les champs présents à la recette
    public void applyTo(Recipe recipe) {
        if (rating != null) {
            recipe.setRating(rating);
        }
        if (favorite != null) {
            recipe.setFavorite(favorite);
        }
    }

    // Getters / setters
    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public Boolean getFavorite() {
        return favorite;
    }

    public void setFavorite(Boolean favorite) {
        this.favorite = favorite;
    }
}
