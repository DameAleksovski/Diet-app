package mk.diet.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/** Слика од напредокот. Самата датотека се чува на диск, тука се само метаподатоците. */
@Entity
public class ProgressPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate date;

    /** Име на датотеката во папката за слики (генерирано, не од корисникот). */
    private String fileName;

    private String contentType;

    private Double weightKg;

    @Column(length = 200)
    private String note;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public Double getWeightKg() { return weightKg; }
    public void setWeightKg(Double weightKg) { this.weightKg = weightKg; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
