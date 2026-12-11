package mk.diet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Мерење на телесна тежина за еден ден. */
@Entity
public class WeightEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(unique = true)
    private LocalDate date;

    @NotNull
    @DecimalMin("20.0")
    @DecimalMax("400.0")
    private Double weightKg;

    @Size(max = 200)
    private String note;

    public WeightEntry() {
    }

    public WeightEntry(LocalDate date, Double weightKg) {
        this.date = date;
        this.weightKg = weightKg;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public Double getWeightKg() { return weightKg; }
    public void setWeightKg(Double weightKg) { this.weightKg = weightKg; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
