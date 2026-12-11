package mk.diet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/** Јадење од каталогот, со хранливи вредности на 100 g и вообичаена порција. */
@Entity
public class FoodItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(unique = true)
    private String name;

    @NotBlank
    @Size(max = 50)
    private String category = "Мои јадења";

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("900.0")
    private Double kcalPer100g;

    @DecimalMin("0.0") @DecimalMax("100.0")
    private Double proteinPer100g = 0.0;

    @DecimalMin("0.0") @DecimalMax("100.0")
    private Double carbsPer100g = 0.0;

    @DecimalMin("0.0") @DecimalMax("100.0")
    private Double fatPer100g = 0.0;

    @NotNull
    @Min(1)
    @Max(3000)
    private Integer portionGrams = 100;

    @Size(max = 50)
    private String portionLabel = "порција";

    /** true = дел од вградениот балкански каталог; false = додадено од корисникот. */
    private boolean builtIn;

    public int kcalFor(double grams) {
        return (int) Math.round(kcalPer100g * grams / 100.0);
    }

    public Double macroFor(Double per100, double grams) {
        return per100 == null ? null : Math.round(per100 * grams / 10.0) / 10.0;
    }

    public int portionKcal() {
        return kcalFor(portionGrams);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Double getKcalPer100g() { return kcalPer100g; }
    public void setKcalPer100g(Double kcalPer100g) { this.kcalPer100g = kcalPer100g; }
    public Double getProteinPer100g() { return proteinPer100g; }
    public void setProteinPer100g(Double v) { this.proteinPer100g = v; }
    public Double getCarbsPer100g() { return carbsPer100g; }
    public void setCarbsPer100g(Double v) { this.carbsPer100g = v; }
    public Double getFatPer100g() { return fatPer100g; }
    public void setFatPer100g(Double v) { this.fatPer100g = v; }
    public Integer getPortionGrams() { return portionGrams; }
    public void setPortionGrams(Integer portionGrams) { this.portionGrams = portionGrams; }
    public String getPortionLabel() { return portionLabel; }
    public void setPortionLabel(String portionLabel) { this.portionLabel = portionLabel; }
    public boolean isBuiltIn() { return builtIn; }
    public void setBuiltIn(boolean builtIn) { this.builtIn = builtIn; }
}
