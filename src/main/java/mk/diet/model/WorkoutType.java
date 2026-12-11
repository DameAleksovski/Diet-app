package mk.diet.model;

public enum WorkoutType {
    STRENGTH("Сила / теретана"),
    CARDIO("Кардио"),
    HIIT("HIIT"),
    FLEXIBILITY("Истегнување / јога"),
    SPORT("Спорт"),
    OTHER("Друго");

    private final String label;

    WorkoutType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
