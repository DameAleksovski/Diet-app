package mk.diet.web;

import jakarta.validation.Valid;
import mk.diet.model.FoodItem;
import mk.diet.service.FoodCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/foods")
public class FoodCatalogController {

    private final FoodCatalogService catalog;

    public FoodCatalogController(FoodCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        fill(model, q, new FoodItem());
        return "foods";
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("item") FoodItem item, BindingResult result, Model model) {
        if (!result.hasErrors()) {
            try {
                catalog.addCustom(item);
                return "redirect:/foods";
            } catch (IllegalArgumentException e) {
                result.rejectValue("name", "duplicate", e.getMessage());
            }
        }
        fill(model, null, item);
        return "foods";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        catalog.deleteCustom(id);
        return "redirect:/foods";
    }

    private void fill(Model model, String q, FoodItem form) {
        model.addAttribute("q", q);
        model.addAttribute("groups", catalog.grouped(q));
        model.addAttribute("item", form);
    }
}
