package fr.urn.mastersime.mealplanner.model;

import jakarta.xml.bind.annotation.XmlRootElement;

// Un ingrédient : nom, quantité, unité (vide = nombre de pièces) et catégorie
@XmlRootElement(name = "ingredient")
public class Ingredient {

    private String name;
    private double quantity;
    private String unit;
    private String category;

    // Constructeur par défaut (JSON-B et JAXB)
    public Ingredient() {
    }

    public Ingredient(String name, double quantity, String unit, String category) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.category = category;
    }

    // Copie avec la quantité multipliée par un facteur (arrondie à 2 décimales)
    public Ingredient scaled(double factor) {
        double scaledQuantity = Math.round(quantity * factor * 100) / 100.0;
        return new Ingredient(name, scaledQuantity, unit, category);
    }

    // Règles de cohérence d'un ingrédient
    public void validate() {
        if (name == null || name.isBlank()) {
            throw new InvalidDataException("Ingredient name is required");
        }
        if (quantity <= 0) {
            throw new InvalidDataException("Quantity of ingredient '" + name + "' must be greater than 0");
        }
    }

    // Getters / setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
