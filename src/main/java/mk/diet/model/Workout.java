package mk.diet.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Еден тренинг или вежба. */
@Entity
public class Workout {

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
    private WorkoutType type = WorkoutType.STRENGTH;

    @Min(0)
    @Max(1440)
    private Integer durationMin;

    @Min(0)
    @Max(10000)
    private Integer caloriesBurned;

    @Min(0)
    @Max(100)
    private Integer sets;

    @Min(0)
    @Max(1000)
    private Integer reps;

    @DecimalMin("0.0")
    @DecimalMax("1000.0")
    private Double loadKg;

    @DecimalMin("0.0")
    @DecimalMax("500.0")
    private Double distanceKm;

    @Size(max = 200)
    private String note;

    public Workout() {
    }

    public Workout(LocalDate date, String name, WorkoutType type, Integer durationMin, Integer caloriesBurned) {
        this.date = date;
        this.name = name;
        this.type = type;
        this.durationMin = durationMin;
        this.caloriesBurned = caloriesBurned;
    }

    /** Краток опис на деталите, пр. „4×10 @ 60 kg“ или „5.0 km“. */
    public String getDetails() {
        StringBuilder sb = new StringBuilder();
        if (sets != null && reps != null) {
            sb.append(sets).append('×').append(reps);
        } else if (sets != null) {
            sb.append(sets).append(" серии");
        } else if (reps != null) {
            sb.append(reps).append(" повт.");
        }
        if (loadKg != null) {
            sb.append(sb.isEmpty() ? "" : " @ ").append(loadKg).append(" kg");
        }
        if (distanceKm != null) {
            sb.append(sb.isEmpty() ? "" : " · ").append(distanceKm).append(" km");
        }
        return sb.toString();
    }

    public int burned() {
        return caloriesBurned == null ? 0 : caloriesBurned;
    }

    public int minutes() {
        return durationMin == null ? 0 : durationMin;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public WorkoutType getType() { return type; }
    public void setType(WorkoutType type) { this.type = type; }
    public Integer getDurationMin() { return durationMin; }
    public void setDurationMin(Integer durationMin) { this.durationMin = durationMin; }
    public Integer getCaloriesBurned() { return caloriesBurned; }
    public void setCaloriesBurned(Integer caloriesBurned) { this.caloriesBurned = caloriesBurned; }
    public Integer getSets() { return sets; }
    public void setSets(Integer sets) { this.sets = sets; }
    public Integer getReps() { return reps; }
    public void setReps(Integer reps) { this.reps = reps; }
    public Double getLoadKg() { return loadKg; }
    public void setLoadKg(Double loadKg) { this.loadKg = loadKg; }
    public Double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Double distanceKm) { this.distanceKm = distanceKm; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
