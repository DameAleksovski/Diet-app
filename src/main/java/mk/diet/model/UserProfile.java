package mk.diet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/** Профил на корисникот: висина, цели. Постои само еден запис (id = 1). */
@Entity
public class UserProfile {

    @Id
    private Long id = 1L;

    @Size(max = 50)
    private String name;

    @DecimalMin("100.0")
    @DecimalMax("250.0")
    private Double heightCm;

    @Min(800)
    @Max(6000)
    private int dailyCalorieGoal = 2000;

    @DecimalMin("20.0")
    @DecimalMax("400.0")
    private Double targetWeightKg;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getHeightCm() { return heightCm; }
    public void setHeightCm(Double heightCm) { this.heightCm = heightCm; }
    public int getDailyCalorieGoal() { return dailyCalorieGoal; }
    public void setDailyCalorieGoal(int dailyCalorieGoal) { this.dailyCalorieGoal = dailyCalorieGoal; }
    public Double getTargetWeightKg() { return targetWeightKg; }
    public void setTargetWeightKg(Double targetWeightKg) { this.targetWeightKg = targetWeightKg; }
}
