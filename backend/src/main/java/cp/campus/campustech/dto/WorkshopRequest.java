package cp.campus.campustech.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class WorkshopRequest {

    @NotBlank
    @Size(max = 150)
    private String title;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @NotBlank
    @Size(max = 120)
    private String mentorName;

    @NotBlank
    @Size(max = 100)
    private String category;

    @NotNull
    @Future
    private LocalDateTime scheduledAt;

    // EJERCICIO 21: entre 1 y 100 cupos. @Positive ya existía; @Max pone el tope.
    @Positive
    @Max(100)
    private int maxCapacity;

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getMentorName() { return mentorName; }
    public String getCategory() { return category; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public int getMaxCapacity() { return maxCapacity; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setMentorName(String mentorName) { this.mentorName = mentorName; }
    public void setCategory(String category) { this.category = category; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
}
