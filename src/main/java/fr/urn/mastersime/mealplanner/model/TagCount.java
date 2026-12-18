package fr.urn.mastersime.mealplanner.model;

// Un tag et le nombre de recettes associées
public class TagCount {

    private String tag;
    private int count;

    // Constructeur par défaut (JSON-B)
    public TagCount() {
    }

    public TagCount(String tag, int count) {
        this.tag = tag;
        this.count = count;
    }

    // Getters / setters
    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
