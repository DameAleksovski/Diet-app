package mk.diet.web;

import mk.diet.model.WeightEntry;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Пресметува точки за едноставен SVG графикон на тежината. */
public record WeightChart(String points, double min, double max, String firstDate, String lastDate) {

    public static final int WIDTH = 600;
    public static final int HEIGHT = 200;
    private static final int PAD = 10;

    public static WeightChart of(List<WeightEntry> ascending) {
        if (ascending.size() < 2) {
            return null;
        }
        double min = ascending.stream().mapToDouble(WeightEntry::getWeightKg).min().orElse(0);
        double max = ascending.stream().mapToDouble(WeightEntry::getWeightKg).max().orElse(0);
        double range = Math.max(max - min, 1.0);
        int n = ascending.size();
        String pts = IntStream.range(0, n).mapToObj(i -> {
            double x = PAD + (WIDTH - 2.0 * PAD) * i / (n - 1);
            double y = PAD + (HEIGHT - 2.0 * PAD) * (max - ascending.get(i).getWeightKg()) / range;
            return String.format(Locale.ROOT, "%.1f,%.1f", x, y);
        }).collect(Collectors.joining(" "));
        return new WeightChart(pts, min, max,
                ascending.get(0).getDate().toString(), ascending.get(n - 1).getDate().toString());
    }
}
