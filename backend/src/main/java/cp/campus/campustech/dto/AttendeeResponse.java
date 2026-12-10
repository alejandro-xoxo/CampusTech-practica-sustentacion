package cp.campus.campustech.dto;

import cp.campus.campustech.model.Enrollment;

import java.time.LocalDateTime;

public record AttendeeResponse(Long enrollmentId, Long userId, String name, String email,
                               LocalDateTime enrolledAt) {

    public static AttendeeResponse from(Enrollment enrollment) {
        var user = enrollment.getUser();
        return new AttendeeResponse(enrollment.getId(), user.getId(), user.getName(), user.getEmail(),
                enrollment.getEnrolledAt());
    }
}
