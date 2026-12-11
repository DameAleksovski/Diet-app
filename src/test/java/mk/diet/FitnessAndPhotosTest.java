package mk.diet;

import mk.diet.model.FoodEntry;
import mk.diet.model.MealType;
import mk.diet.model.Workout;
import mk.diet.model.WorkoutType;
import mk.diet.service.DietService;
import mk.diet.service.FitnessService;
import mk.diet.service.PhotoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:fitnessdb",
        "diet.photos-dir=target/test-photos"})
class FitnessAndPhotosTest {

    // минимален валиден PNG заглавие
    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};

    @Autowired DietService diet;
    @Autowired FitnessService fitness;
    @Autowired PhotoService photos;
    @Autowired MockMvc mvc;

    @Test
    void workoutCaloriesReduceNet() {
        LocalDate day = LocalDate.of(2026, 4, 1);
        diet.addFood(new FoodEntry(day, "Ручек", MealType.LUNCH, 800));
        fitness.add(new Workout(day, "Трчање", WorkoutType.CARDIO, 30, 300));
        var s = diet.dailySummary(day);
        assertEquals(300, s.burnedCalories());
        assertEquals(500, s.netCalories());
        assertEquals(s.goal() - 500, s.remaining());
    }

    @Test
    void workoutDetails() {
        Workout w = new Workout(LocalDate.now(), "Бенч", WorkoutType.STRENGTH, 45, null);
        w.setSets(4);
        w.setReps(10);
        w.setLoadKg(60.0);
        assertEquals("4×10 @ 60.0 kg", w.getDetails());
    }

    @Test
    void fitnessPage() throws Exception {
        mvc.perform(post("/fitness").param("date", LocalDate.now().toString()).param("name", "Чучњеви")
                        .param("type", "STRENGTH").param("sets", "3").param("reps", "12").param("durationMin", "20"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/fitness")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Чучњеви")))
                .andExpect(content().string(containsString("3×12")));
        mvc.perform(post("/fitness").param("date", "2026-01-01").param("name", "").param("type", "CARDIO"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("errors")));
    }

    @Test
    void photoUploadServeDelete() throws Exception {
        mvc.perform(multipart("/photos").file(new MockMultipartFile("file", "a.png", "image/png", PNG))
                        .param("date", "2026-01-01").param("weightKg", "85"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(multipart("/photos").file(new MockMultipartFile("file", "b.png", "image/png", PNG))
                        .param("date", "2026-03-01").param("weightKg", "80.5"))
                .andExpect(status().is3xxRedirection());
        var all = photos.all();
        assertEquals(2, all.size());
        mvc.perform(get("/photos")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Пред и потоа")))
                .andExpect(content().string(containsString("-4.5 kg")));
        Long id = all.get(0).getId();
        mvc.perform(get("/photos/" + id + "/file")).andExpect(status().isOk())
                .andExpect(content().contentType("image/png"));
        var path = photos.pathOf(all.get(0));
        assertTrue(Files.exists(path));
        mvc.perform(post("/photos/" + id + "/delete")).andExpect(status().is3xxRedirection());
        assertFalse(Files.exists(path));
    }

    @Test
    void rejectsNonImage() throws Exception {
        int before = photos.all().size();
        mvc.perform(multipart("/photos").file(new MockMultipartFile("file", "x.png", "image/png", "<html>".getBytes())))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
        assertEquals(before, photos.all().size());
    }
}
