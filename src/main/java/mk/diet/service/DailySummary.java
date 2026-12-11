package mk.diet.service;

import mk.diet.model.FoodEntry;
import mk.diet.model.Workout;

import java.time.LocalDate;
import java.util.List;

/** Збир за еден ден: внесени и потрошени калории, цел и макронутриенти. */
public record DailySummary(LocalDate date, List<FoodEntry> entries, List<Workout> workouts, int goal) {

    public int totalCalories() {
        return entries.stream().mapToInt(FoodEntry::getCalories).sum();
    }

    /** Калории потрошени со тренинг. */
    public int burnedCalories() {
        return workouts.stream().mapToInt(Workout::burned).sum();
    }

    /** Нето калории = внесени - потрошени со тренинг. */
    public int netCalories() {
        return totalCalories() - burnedCalories();
    }

    public int remaining() {
        return goal - netCalories();
    }

    public int percentOfGoal() {
        return goal <= 0 ? 0 : Math.max(0, Math.round(netCalories() * 100f / goal));
    }

    public double totalProtein() {
        return sum(entries.stream().map(FoodEntry::getProtein).toList());
    }

    public double totalCarbs() {
        return sum(entries.stream().map(FoodEntry::getCarbs).toList());
    }

    public double totalFat() {
        return sum(entries.stream().map(FoodEntry::getFat).toList());
    }

    private static double sum(List<Double> values) {
        double s = values.stream().filter(v -> v != null).mapToDouble(Double::doubleValue).sum();
        return Math.round(s * 10.0) / 10.0;
    }
}
