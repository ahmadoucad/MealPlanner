package fr.urn.mastersime.mealplanner.repository;

import fr.urn.mastersime.mealplanner.model.InvalidDataException;
import fr.urn.mastersime.mealplanner.model.MealSlot;
import fr.urn.mastersime.mealplanner.model.WeeklyMenu;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

// Gestion du menu de la semaine courante, initialement vide
@ApplicationScoped
public class MenuRepository {

    @Inject
    private RecipeRepository recipeRepository;

    // Créneaux triés par jour puis par repas
    private final Map<String, MealSlot> slots = new TreeMap<>();
    private String week = WeeklyMenu.currentWeek();

    // Menu de la semaine courante
    public synchronized WeeklyMenu getMenu() {
        resetIfNewWeek();
        return new WeeklyMenu(week, new ArrayList<>(slots.values()));
    }

    // Affectation d'une recette à un créneau : true si le créneau était vide (création)
    public synchronized boolean put(String day, String meal, MealSlot slot) {
        resetIfNewWeek();
        slot.setDay(day);
        slot.setMeal(meal);
        slot.validate();
        if (recipeRepository.findById(slot.getRecipeId()) == null) {
            throw new InvalidDataException("Recipe " + slot.getRecipeId() + " does not exist");
        }
        return slots.put(slot.key(), slot) == null;
    }

    // Vidage d'un créneau (false s'il était déjà vide)
    public synchronized boolean delete(String day, String meal) {
        MealSlot slot = new MealSlot();
        slot.setDay(day);
        slot.setMeal(meal);
        return slots.remove(slot.key()) != null;
    }

    // Vidage de toute la semaine
    public synchronized void clear() {
        slots.clear();
    }

    // Premier créneau qui utilise la recette (null si aucun)
    public synchronized MealSlot findSlotUsing(int recipeId) {
        for (MealSlot slot : slots.values()) {
            if (slot.getRecipeId() == recipeId) {
                return slot;
            }
        }
        return null;
    }

    // Nouvelle semaine : le menu repart à vide
    private void resetIfNewWeek() {
        String current = WeeklyMenu.currentWeek();
        if (!current.equals(week)) {
            week = current;
            slots.clear();
        }
    }
}
