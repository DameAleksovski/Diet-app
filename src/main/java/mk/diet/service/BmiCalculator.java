package mk.diet.service;

/** Пресметка и категоризација на BMI (индекс на телесна маса). */
public final class BmiCalculator {

    private BmiCalculator() {
    }

    public static Double bmi(Double weightKg, Double heightCm) {
        if (weightKg == null || heightCm == null || heightCm <= 0) {
            return null;
        }
        double m = heightCm / 100.0;
        return Math.round(weightKg / (m * m) * 10.0) / 10.0;
    }

    public static String category(Double bmi) {
        if (bmi == null) return "";
        if (bmi < 18.5) return "Потхранетост";
        if (bmi < 25) return "Нормална тежина";
        if (bmi < 30) return "Прекумерна тежина";
        return "Дебелина";
    }
}
