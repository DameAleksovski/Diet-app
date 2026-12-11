package mk.diet.service;

import mk.diet.model.FoodEntry;

import java.time.LocalDate;
import java.util.List;

/** Збир за еден ден: внесени калории, цел и макронутриенти. */
public record DailySummary(LocalDate date, List<FoodEntry> entries, int goal) {

    public int totalCalories() {
        return entries.stream().mapToInt(FoodEntry::getCalories).sum();
    }

    public int remaining() {
        return goal - totalCalories();
    }

    public int percentOfGoal() {
        return goal <= 0 ? 0 : Math.round(totalCalories() * 100f / goal);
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
