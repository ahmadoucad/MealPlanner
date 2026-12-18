package fr.urn.mastersime.mealplanner.model;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.ArrayList;
import java.util.List;

// Une recette, telle que décrite dans recipes.json
@XmlRootElement(name = "recipe")
public class Recipe {

    private int id;
    private String title;
    private String description;
    private Integer duration;
    private Integer servings;
    private List<String> tags = new ArrayList<>();
    private Integer rating;
    private boolean favorite;
    private List<Ingredient> ingredients = new ArrayList<>();
    private List<String> steps = new ArrayList<>();

    // Constructeur par défaut (JSON-B et JAXB)
    public Recipe() {
    }

    // Copie de la recette pour un autre nombre de personnes
    public Recipe scaledTo(int newServings) {
        double factor = (double) newServings / servings;
        Recipe copy = new Recipe();
        copy.id = id;
        copy.title = title;
        copy.description = description;
        copy.duration = duration;
        copy.servings = newServings;
        copy.tags = new ArrayList<>(tags);
        copy.rating = rating;
        copy.favorite = favorite;
        copy.steps = new ArrayList<>(steps);
        for (Ingredient ingredient : ingredients) {
            copy.ingredients.add(ingredient.scaled(factor));
        }
        return copy;
    }

    // Règles de cohérence d'une recette (InvalidDataException si une règle n'est pas respectée)
    public void validate() {
        if (title == null || title.isBlank()) {
            throw new InvalidDataException("Title is required");
        }
        if (duration == null || duration <= 0) {
            throw new InvalidDataException("Duration must be greater than 0");
        }
        if (servings == null || servings <= 0) {
            throw new InvalidDataException("Servings must be greater than 0");
        }
        validateRating(rating);
        if (tags == null) {
            tags = new ArrayList<>();
        }
        if (steps == null) {
            steps = new ArrayList<>();
        }
        if (ingredients == null) {
            ingredients = new ArrayList<>();
        }
        for (Ingredient ingredient : ingredients) {
            if (ingredient == null) {
                throw new InvalidDataException("Ingredient must not be null");
            }
            ingredient.validate();
        }
    }

    // Une note est absente ou comprise entre 1 et 5
    public static void validateRating(Integer rating) {
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new InvalidDataException("Rating must be between 1 and 5");
        }
    }

    // Recherche par mot-clé dans le titre (sans tenir compte de la casse)
    public boolean matchesKeyword(String keyword) {
        return keyword == null || keyword.isBlank()
                || title.toLowerCase().contains(keyword.trim().toLowerCase());
    }

    // Filtre par tag
    public boolean hasTag(String tag) {
        return tag == null || tag.isBlank() || tags.contains(tag.trim());
    }

    // Filtre par durée maximale
    public boolean lastsAtMost(Integer maxTime) {
        return maxTime == null || duration <= maxTime;
    }

    // Getters / setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getServings() {
        return servings;
    }

    public void setServings(Integer servings) {
        this.servings = servings;
    }

    @XmlElementWrapper(name = "tags")
    @XmlElement(name = "tag")
    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    @XmlElementWrapper(name = "ingredients")
    @XmlElement(name = "ingredient")
    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients;
    }

    @XmlElementWrapper(name = "steps")
    @XmlElement(name = "step")
    public List<String> getSteps() {
        return steps;
    }

    public void setSteps(List<String> steps) {
        this.steps = steps;
    }
}
