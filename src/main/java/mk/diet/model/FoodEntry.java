package mk.diet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Еден внес на храна (оброк) со калории. */
@Entity
public class FoodEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private LocalDate date;

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    private MealType mealType = MealType.BREAKFAST;

    @Min(0)
    @Max(10000)
    private int calories;

    @PositiveOrZero
    private Double protein;

    @PositiveOrZero
    private Double carbs;

    @PositiveOrZero
    private Double fat;

    public FoodEntry() {
    }

    public FoodEntry(LocalDate date, String name, MealType mealType, int calories) {
        this.date = date;
        this.name = name;
        this.mealType = mealType;
        this.calories = calories;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public MealType getMealType() { return mealType; }
    public void setMealType(MealType mealType) { this.mealType = mealType; }
    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }
    public Double getProtein() { return protein; }
    public void setProtein(Double protein) { this.protein = protein; }
    public Double getCarbs() { return carbs; }
    public void setCarbs(Double carbs) { this.carbs = carbs; }
    public Double getFat() { return fat; }
    public void setFat(Double fat) { this.fat = fat; }
}
