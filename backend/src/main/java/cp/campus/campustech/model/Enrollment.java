package cp.campus.campustech.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/**
 * A user's seat in a workshop. The unique constraint is the last line of defence against duplicates.
 */
@Entity
@Table(name = "enrollments", uniqueConstraints = @UniqueConstraint(
        name = "uk_enrollments_user_workshop", columnNames = {"user_id", "workshop_id"}))
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    @Column(nullable = false)
    private LocalDateTime enrolledAt;

    protected Enrollment() {
    }

    public Enrollment(User user, Workshop workshop, LocalDateTime enrolledAt) {
        this.user = user;
        this.workshop = workshop;
        this.enrolledAt = enrolledAt;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Workshop getWorkshop() {
        return workshop;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }
}
