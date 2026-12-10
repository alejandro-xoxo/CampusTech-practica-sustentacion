package cp.campus.campustech.repository;

import cp.campus.campustech.model.Enrollment;
import cp.campus.campustech.model.WorkshopStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByUserIdAndWorkshopId(Long userId, Long workshopId);

    long countByWorkshopId(Long workshopId);

    // EJERCICIO 10: WorkshopStatus navega por la relación: enrollment.workshop.status.
    long countByUserIdAndWorkshopStatus(Long userId, WorkshopStatus status);

    Optional<Enrollment> findByUserIdAndWorkshopId(Long userId, Long workshopId);

    @Query("select e from Enrollment e join fetch e.workshop where e.user.id = :userId order by e.enrolledAt desc")
    List<Enrollment> findByUserIdWithWorkshop(@Param("userId") Long userId);

    @Query("select e from Enrollment e join fetch e.user where e.workshop.id = :workshopId order by e.enrolledAt asc")
    List<Enrollment> findByWorkshopIdWithUser(@Param("workshopId") Long workshopId);
}
