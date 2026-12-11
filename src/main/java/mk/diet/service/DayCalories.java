package mk.diet.service;

import java.time.LocalDate;

public record DayCalories(LocalDate date, int calories, int goal) {
    public int percentOfGoal() {
        return goal <= 0 ? 0 : Math.min(150, Math.round(calories * 100f / goal));
    }

    public boolean overGoal() {
        return calories > goal;
    }
}
