package fr.urn.mastersime.mealplanner.model;

import java.util.List;

// Un créneau du menu : jour, repas, recette et nombre de personnes
public class MealSlot {

    public static final List<String> DAYS =
            List.of("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday");
    public static final List<String> MEALS = List.of("lunch", "dinner");

    private String day;
    private String meal;
    private Integer recipeId;
    private Integer servings;

    // Constructeur par défaut (JSON-B)
    public MealSlot() {
    }

    // Règles de cohérence d'un créneau (l'existence de la recette est vérifiée par MenuRepository)
    public void validate() {
        if (!DAYS.contains(day)) {
            throw new InvalidDataException("Unknown day '" + day + "'");
        }
        if (!MEALS.contains(meal)) {
            throw new InvalidDataException("Unknown meal '" + meal + "'");
        }
        if (recipeId == null) {
            throw new InvalidDataException("recipeId is required");
        }
        if (servings == null || servings <= 0) {
            throw new InvalidDataException("Servings must be greater than 0");
        }
    }

    // Clé unique du créneau, utilisée aussi pour le tri (jour puis repas)
    public String key() {
        return DAYS.indexOf(day) + "-" + MEALS.indexOf(meal);
    }

    // Getters / setters
    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getMeal() {
        return meal;
    }

    public void setMeal(String meal) {
        this.meal = meal;
    }

    public Integer getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(Integer recipeId) {
        this.recipeId = recipeId;
    }

    public Integer getServings() {
        return servings;
    }

    public void setServings(Integer servings) {
        this.servings = servings;
    }
}
