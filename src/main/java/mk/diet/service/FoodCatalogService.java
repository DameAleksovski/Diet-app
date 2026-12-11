package mk.diet.service;

import mk.diet.model.FoodEntry;
import mk.diet.model.FoodItem;
import mk.diet.model.MealType;
import mk.diet.repo.FoodItemRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Каталог на балканска храна. При старт ги додава вградените јадења што ги нема во базата. */
@Service
@Transactional
public class FoodCatalogService implements ApplicationRunner {

    private final FoodItemRepository items;

    public FoodCatalogService(FoodItemRepository items) {
        this.items = items;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        seed();
    }

    void seed() throws IOException {
        var res = new ClassPathResource("balkan-foods.csv");
        try (var r = new BufferedReader(new InputStreamReader(res.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.strip();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] c = line.split(";");
                if (c.length < 8 || items.existsByNameIgnoreCase(c[0])) continue;
                FoodItem f = new FoodItem();
                f.setName(c[0]);
                f.setCategory(c[1]);
                f.setKcalPer100g(Double.parseDouble(c[2]));
                f.setProteinPer100g(Double.parseDouble(c[3]));
                f.setCarbsPer100g(Double.parseDouble(c[4]));
                f.setFatPer100g(Double.parseDouble(c[5]));
                f.setPortionGrams(Integer.parseInt(c[6]));
                f.setPortionLabel(c[7]);
                f.setBuiltIn(true);
                items.save(f);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<FoodItem> search(String q) {
        return q == null || q.isBlank()
                ? items.findAllByOrderByCategoryAscNameAsc()
                : items.findByNameContainingIgnoreCaseOrderByCategoryAscNameAsc(q.strip());
    }

    /** Јадења групирани по категорија (редоследот е зачуван). */
    @Transactional(readOnly = true)
    public Map<String, List<FoodItem>> grouped(String q) {
        return search(q).stream().collect(Collectors.groupingBy(FoodItem::getCategory, LinkedHashMap::new, Collectors.toList()));
    }

    public FoodItem addCustom(FoodItem item) {
        if (items.existsByNameIgnoreCase(item.getName().strip())) {
            throw new IllegalArgumentException("Веќе постои јадење со тоа име.");
        }
        item.setId(null);
        item.setName(item.getName().strip());
        item.setBuiltIn(false);
        return items.save(item);
    }

    public void deleteCustom(Long id) {
        items.findById(id).filter(i -> !i.isBuiltIn()).ifPresent(items::delete);
    }

    /** Прави внес во дневникот од јадење од каталогот и количина (во грамови или порции). */
    @Transactional(readOnly = true)
    public FoodEntry toEntry(Long itemId, double amount, boolean portions, MealType meal, LocalDate date) {
        FoodItem item = items.findById(itemId).orElseThrow(() -> new IllegalArgumentException("Непознато јадење."));
        if (amount <= 0 || amount > 5000) {
            throw new IllegalArgumentException("Невалидна количина.");
        }
        double grams = portions ? amount * item.getPortionGrams() : amount;
        String qty = portions
                ? fmt(amount) + " × " + item.getPortionLabel() + " (" + Math.round(grams) + " g)"
                : Math.round(grams) + " g";
        String name = item.getName() + " · " + qty;
        FoodEntry e = new FoodEntry(date, name.length() > 100 ? name.substring(0, 100) : name, meal, item.kcalFor(grams));
        e.setProtein(item.macroFor(item.getProteinPer100g(), grams));
        e.setCarbs(item.macroFor(item.getCarbsPer100g(), grams));
        e.setFat(item.macroFor(item.getFatPer100g(), grams));
        return e;
    }

    private static String fmt(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }
}
