package mk.diet.web;

import jakarta.validation.Valid;
import mk.diet.model.Workout;
import mk.diet.model.WorkoutType;
import mk.diet.service.FitnessService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/fitness")
public class FitnessController {

    private static final int HISTORY_DAYS = 30;

    private final FitnessService service;

    public FitnessController(FitnessService service) {
        this.service = service;
    }

    @GetMapping
    public String page(Model model) {
        Workout blank = new Workout();
        blank.setDate(LocalDate.now());
        fill(model, blank);
        return "fitness";
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("workout") Workout workout, BindingResult result, Model model) {
        if (result.hasErrors()) {
            fill(model, workout);
            return "fitness";
        }
        service.add(workout);
        return "redirect:/fitness";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/fitness";
    }

    private void fill(Model model, Workout form) {
        LocalDate today = LocalDate.now();
        model.addAttribute("workout", form);
        model.addAttribute("types", WorkoutType.values());
        model.addAttribute("week", service.week(today));
        model.addAttribute("month", service.lastDays(today, HISTORY_DAYS));
        model.addAttribute("history", service.between(today.minusDays(HISTORY_DAYS - 1L), today.plusDays(1)));
    }
}
