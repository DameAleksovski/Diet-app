package mk.diet;

import mk.diet.model.MealType;
import mk.diet.repo.FoodItemRepository;
import mk.diet.service.DietService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:balkandb")
class BalkanFoodTest {

    @Autowired FoodItemRepository items;
    @Autowired DietService diet;
    @Autowired MockMvc mvc;

    @Test
    void catalogIsSeeded() {
        assertTrue(items.count() > 80);
        assertTrue(items.existsByNameIgnoreCase("Тавче гравче"));
        assertTrue(items.existsByNameIgnoreCase("бурек со месо"));
    }

    @Test
    void quickAddByPortionAndGrams() throws Exception {
        Long burek = items.findByNameContainingIgnoreCaseOrderByCategoryAscNameAsc("Бурек со месо").get(0).getId();
        LocalDate day = LocalDate.of(2026, 5, 1);
        mvc.perform(post("/food/quick").param("itemId", burek.toString()).param("amount", "1")
                        .param("unit", "portion").param("mealType", MealType.BREAKFAST.name()).param("date", day.toString()))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post("/food/quick").param("itemId", burek.toString()).param("amount", "100")
                        .param("unit", "g").param("mealType", MealType.SNACK.name()).param("date", day.toString()))
                .andExpect(status().is3xxRedirection());
        var s = diet.dailySummary(day);
        assertEquals(2, s.entries().size());
        assertEquals(700 + 280, s.totalCalories()); // 250 g × 2.8 + 100 g × 2.8
        assertTrue(s.entries().get(0).getName().startsWith("Бурек со месо"));
        mvc.perform(get("/").param("date", day.toString())).andExpect(status().isOk())
                .andExpect(content().string(containsString("Брз внес")))
                .andExpect(content().string(containsString("Ајвар")));
    }

    @Test
    void customFoodAndSearch() throws Exception {
        mvc.perform(post("/foods").param("name", "Мамина сарма").param("category", "Мои јадења")
                        .param("kcalPer100g", "170").param("portionGrams", "300").param("portionLabel", "чинија"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/foods").param("q", "мамина")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Мамина сарма")))
                .andExpect(content().string(containsString("510")));
        // дупликат
        mvc.perform(post("/foods").param("name", "мамина сарма").param("category", "Мои јадења")
                        .param("kcalPer100g", "170").param("portionGrams", "300"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Веќе постои")));
    }
}
