package cp.campus.campustech.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "workshops")
public class Workshop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false, length = 120)
    private String mentorName;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(nullable = false)
    private LocalDateTime scheduledAt;

    @Column(nullable = false)
    private int maxCapacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private WorkshopStatus status;

    // EJERCICIO 5: campo nuevo, opcional. Sin nullable = false: la tabla ya tiene filas y una
    // columna obligatoria nueva haría fallar el arranque. JPA la crea sola por ddl-auto=update.
    @Column(length = 200)
    private String location;

    protected Workshop() {
    }

    public Workshop(String title, String description, String mentorName, String category,
                    LocalDateTime scheduledAt, int maxCapacity) {
        this.title = title;
        this.description = description;
        this.mentorName = mentorName;
        this.category = category;
        this.scheduledAt = scheduledAt;
        this.maxCapacity = maxCapacity;
        this.status = WorkshopStatus.PROGRAMADO;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getMentorName() {
        return mentorName;
    }

    public String getCategory() {
        return category;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public WorkshopStatus getStatus() {
        return status;
    }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setMentorName(String mentorName) { this.mentorName = mentorName; }
    public void setCategory(String category) { this.category = category; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
    public void setStatus(WorkshopStatus status) { this.status = status; }

    // EJERCICIO 5: no se cambia el constructor porque las pruebas lo usan con 6 datos.
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
