package cp.campus.campustech.repository;

import cp.campus.campustech.model.Workshop;
import cp.campus.campustech.model.WorkshopStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Workshop w where w.id = :id")
    Optional<Workshop> findByIdForUpdate(@Param("id") Long id);


    List<Workshop> findByStatus(WorkshopStatus status);

    List<Workshop> findByCategory(String category);

    List<Workshop> findByStatusAndCategory(WorkshopStatus status, String category);

    // EJERCICIO 17: @Query con JPQL. distinct quita las repetidas.
    // JPQL se escribe sobre la entidad (Workshop) y sus atributos, no sobre la tabla.
    @Query("select distinct w.category from Workshop w order by w.category")
    List<String> findDistinctCategories();
}
