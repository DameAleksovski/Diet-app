package mk.diet.web;

import jakarta.validation.Valid;
import mk.diet.model.FoodEntry;
import mk.diet.model.MealType;
import mk.diet.model.UserProfile;
import mk.diet.model.WeightEntry;
import mk.diet.service.BmiCalculator;
import mk.diet.service.DietService;
import mk.diet.service.FoodCatalogService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
public class DashboardController {

    private final DietService service;
    private final FoodCatalogService catalog;

    public DashboardController(DietService service, FoodCatalogService catalog) {
        this.service = service;
        this.catalog = catalog;
    }

    // ---------- Дневник на калории ----------

    @GetMapping("/")
    public String dashboard(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                            Model model) {
        LocalDate day = date != null ? date : LocalDate.now();
        FoodEntry blank = new FoodEntry();
        blank.setDate(day);
        fillDashboard(model, day, blank);
        return "dashboard";
    }

    @PostMapping("/food")
    public String addFood(@Valid @ModelAttribute("food") FoodEntry food, BindingResult result, Model model) {
        if (result.hasErrors()) {
            LocalDate day = food.getDate() != null ? food.getDate() : LocalDate.now();
            fillDashboard(model, day, food);
            return "dashboard";
        }
        service.addFood(food);
        return "redirect:/?date=" + food.getDate();
    }

    /** Брз внес од каталогот на балканска храна. */
    @PostMapping("/food/quick")
    public String quickAdd(@RequestParam Long itemId,
                           @RequestParam double amount,
                           @RequestParam(defaultValue = "portion") String unit,
                           @RequestParam MealType mealType,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                           RedirectAttributes ra) {
        try {
            service.addFood(catalog.toEntry(itemId, amount, !"g".equals(unit), mealType, date));
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("quickError", e.getMessage());
        }
        return "redirect:/?date=" + date;
    }

    @PostMapping("/food/{id}/delete")
    public String deleteFood(@PathVariable Long id, @RequestParam String date) {
        service.deleteFood(id);
        return "redirect:/?date=" + LocalDate.parse(date);
    }

    private void fillDashboard(Model model, LocalDate day, FoodEntry form) {
        model.addAttribute("day", day);
        model.addAttribute("prevDay", day.minusDays(1));
        model.addAttribute("nextDay", day.plusDays(1));
        model.addAttribute("isToday", day.equals(LocalDate.now()));
        model.addAttribute("summary", service.dailySummary(day));
        model.addAttribute("history", service.caloriesHistory(day, 7));
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("food", form);
        model.addAttribute("latestWeight", service.latestWeight().orElse(null));
        model.addAttribute("catalog", catalog.grouped(null));
    }

    // ---------- Тежина ----------

    @GetMapping("/weight")
    public String weight(Model model) {
        WeightEntry blank = new WeightEntry();
        blank.setDate(LocalDate.now());
        service.latestWeight().ifPresent(w -> blank.setWeightKg(w.getWeightKg()));
        fillWeight(model, blank);
        return "weight";
    }

    @PostMapping("/weight")
    public String saveWeight(@Valid @ModelAttribute("weight") WeightEntry weight, BindingResult result, Model model) {
        if (result.hasErrors()) {
            fillWeight(model, weight);
            return "weight";
        }
        service.saveWeight(weight);
        return "redirect:/weight";
    }

    @PostMapping("/weight/{id}/delete")
    public String deleteWeight(@PathVariable Long id) {
        service.deleteWeight(id);
        return "redirect:/weight";
    }

    private void fillWeight(Model model, WeightEntry form) {
        UserProfile profile = service.getProfile();
        var history = service.weightHistory();
        var ascending = service.weightHistoryAsc();
        model.addAttribute("weight", form);
        model.addAttribute("history", history);
        model.addAttribute("profile", profile);
        model.addAttribute("chart", WeightChart.of(ascending));
        WeightEntry latest = history.isEmpty() ? null : history.get(0);
        WeightEntry first = ascending.isEmpty() ? null : ascending.get(0);
        Double bmi = latest == null ? null : BmiCalculator.bmi(latest.getWeightKg(), profile.getHeightCm());
        model.addAttribute("latest", latest);
        model.addAttribute("bmi", bmi);
        model.addAttribute("bmiCategory", BmiCalculator.category(bmi));
        model.addAttribute("change", latest == null || first == null ? null
                : Math.round((latest.getWeightKg() - first.getWeightKg()) * 10.0) / 10.0);
        model.addAttribute("toTarget", latest == null || profile.getTargetWeightKg() == null ? null
                : Math.round((latest.getWeightKg() - profile.getTargetWeightKg()) * 10.0) / 10.0);
    }

    // ---------- Профил ----------

    @GetMapping("/profile")
    public String profile(Model model) {
        model.addAttribute("profile", service.getProfile());
        return "profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@Valid @ModelAttribute("profile") UserProfile profile, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "profile";
        }
        service.saveProfile(profile);
        model.addAttribute("saved", true);
        return "profile";
    }
}
