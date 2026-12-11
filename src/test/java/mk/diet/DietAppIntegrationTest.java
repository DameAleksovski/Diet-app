package mk.diet;

import mk.diet.model.FoodEntry;
import mk.diet.model.MealType;
import mk.diet.model.WeightEntry;
import mk.diet.service.DietService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
class DietAppIntegrationTest {

    @Autowired
    DietService service;

    @Autowired
    MockMvc mvc;

    @Test
    void dailySummaryAddsCalories() {
        LocalDate day = LocalDate.of(2026, 1, 5);
        service.addFood(new FoodEntry(day, "Јогурт", MealType.BREAKFAST, 150));
        service.addFood(new FoodEntry(day, "Пилешко", MealType.LUNCH, 450));
        var summary = service.dailySummary(day);
        assertEquals(600, summary.totalCalories());
        assertEquals(summary.goal() - 600, summary.remaining());
    }

    @Test
    void weightForSameDayIsReplaced() {
        LocalDate day = LocalDate.of(2026, 2, 1);
        service.saveWeight(new WeightEntry(day, 80.0));
        service.saveWeight(new WeightEntry(day, 79.5));
        assertEquals(1, service.weightHistory().stream().filter(w -> w.getDate().equals(day)).count());
    }

    @Test
    void pagesRender() throws Exception {
        mvc.perform(post("/food").param("date", "2026-03-01").param("name", "Банана")
                        .param("mealType", "SNACK").param("calories", "105"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/").param("date", "2026-03-01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Банана")));
        mvc.perform(post("/weight").param("date", "2026-03-01").param("weightKg", "78.2"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post("/weight").param("date", "2026-03-02").param("weightKg", "77.9"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/weight")).andExpect(status().isOk())
                .andExpect(content().string(containsString("77.9")))
                .andExpect(content().string(containsString("polyline")));
        mvc.perform(get("/profile")).andExpect(status().isOk());
    }

    @Test
    void invalidFoodShowsErrors() throws Exception {
        mvc.perform(post("/food").param("date", "2026-03-01").param("name", "")
                        .param("mealType", "SNACK").param("calories", "-5"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("errors")));
    }
}
