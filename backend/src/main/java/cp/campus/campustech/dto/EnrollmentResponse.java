package cp.campus.campustech.dto;

import cp.campus.campustech.model.Enrollment;
import cp.campus.campustech.model.WorkshopStatus;

import java.time.LocalDateTime;

public record EnrollmentResponse(Long id, LocalDateTime enrolledAt, WorkshopSummary workshop) {

    public record WorkshopSummary(Long id, String title, LocalDateTime scheduledAt, WorkshopStatus status) {
    }

    public static EnrollmentResponse from(Enrollment enrollment) {
        var workshop = enrollment.getWorkshop();
        return new EnrollmentResponse(enrollment.getId(), enrollment.getEnrolledAt(),
                new WorkshopSummary(workshop.getId(), workshop.getTitle(), workshop.getScheduledAt(),
                        workshop.getStatus()));
    }
}
