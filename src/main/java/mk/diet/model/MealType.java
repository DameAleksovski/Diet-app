package mk.diet.model;

public enum MealType {
    BREAKFAST("Појадок"),
    LUNCH("Ручек"),
    DINNER("Вечера"),
    SNACK("Ужина");

    private final String label;

    MealType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
