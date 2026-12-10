package cp.campus.campustech.dto;

import cp.campus.campustech.model.WorkshopStatus;

import java.time.LocalDateTime;

public class WorkshopResponse {

    private Long id;
    private String title;
    private String description;
    private String mentorName;
    private String category;
    private LocalDateTime scheduledAt;
    private int maxCapacity;
    private int availableSpots;
    private WorkshopStatus status;
    private String location; // EJERCICIO 5

    public WorkshopResponse(Long id, String title, String description, String mentorName,
                            String category, LocalDateTime scheduledAt, int maxCapacity,
                            int availableSpots, WorkshopStatus status, String location) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.mentorName = mentorName;
        this.category = category;
        this.scheduledAt = scheduledAt;
        this.maxCapacity = maxCapacity;
        this.availableSpots = availableSpots;
        this.status = status;
        this.location = location; // EJERCICIO 5
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getMentorName() { return mentorName; }
    public String getCategory() { return category; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public int getMaxCapacity() { return maxCapacity; }
    public int getAvailableSpots() { return availableSpots; }
    public WorkshopStatus getStatus() { return status; }
    public String getLocation() { return location; } // EJERCICIO 5
}
