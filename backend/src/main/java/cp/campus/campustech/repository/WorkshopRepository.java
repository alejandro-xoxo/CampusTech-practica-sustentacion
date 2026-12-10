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

    // EJERCICIO 20: IgnoreCase compara sin importar mayúsculas.
    List<Workshop> findByCategoryIgnoreCase(String category);

    // EJERCICIO 20: IgnoreCase se aplica a la categoría; el estado es un enum y se compara igual que antes.
    List<Workshop> findByStatusAndCategoryIgnoreCase(WorkshopStatus status, String category);
}
