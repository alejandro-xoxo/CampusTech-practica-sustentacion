package cp.campus.campustech.repository;

import cp.campus.campustech.model.Workshop;
import cp.campus.campustech.model.WorkshopStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Workshop w where w.id = :id")
    Optional<Workshop> findByIdForUpdate(@Param("id") Long id);


    List<Workshop> findByStatus(WorkshopStatus status);

    List<Workshop> findByCategory(String category);

    List<Workshop> findByStatusAndCategory(WorkshopStatus status, String category);

    // EJERCICIO 1: buscar talleres por mentor.
    // Containing = LIKE '%texto%'; IgnoreCase = sin importar mayúsculas.
    List<Workshop> findByMentorNameContainingIgnoreCase(String mentorName);

    // EJERCICIO 9: countBy cuenta en la base sin traer las filas.
    long countByStatus(WorkshopStatus status);

    // EJERCICIO 11: existsBy devuelve true o false sin traer el taller.
    boolean existsByTitleIgnoreCaseAndScheduledAt(String title, LocalDateTime scheduledAt);

    // EJERCICIO 12: Between incluye las dos fechas.
    List<Workshop> findByScheduledAtBetweenOrderByScheduledAtAsc(LocalDateTime from, LocalDateTime to);

    // EJERCICIO 3: próximos talleres. After = fecha mayor que; OrderBy...Asc = del más cercano al más lejano.
    List<Workshop> findByStatusAndScheduledAtAfterOrderByScheduledAtAsc(WorkshopStatus status, LocalDateTime date);
}
