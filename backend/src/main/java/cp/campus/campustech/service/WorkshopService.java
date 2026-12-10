package cp.campus.campustech.service;

import cp.campus.campustech.dto.WorkshopPageResponse;
import cp.campus.campustech.dto.WorkshopRequest;
import cp.campus.campustech.dto.WorkshopResponse;
import cp.campus.campustech.exception.BusinessRuleException;
import cp.campus.campustech.model.Workshop;
import cp.campus.campustech.model.WorkshopStatus;
import cp.campus.campustech.repository.EnrollmentRepository;
import cp.campus.campustech.repository.WorkshopRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final EnrollmentRepository enrollmentRepository;

    public WorkshopService(WorkshopRepository workshopRepository,
                           EnrollmentRepository enrollmentRepository) {
        this.workshopRepository = workshopRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<WorkshopResponse> findAll(WorkshopStatus status, String category) {
        List<Workshop> workshops;

        if (status != null && category != null) {
            workshops = workshopRepository.findByStatusAndCategory(status, category);
        } else if (status != null) {
            workshops = workshopRepository.findByStatus(status);
        } else if (category != null) {
            workshops = workshopRepository.findByCategory(category);
        } else {
            workshops = workshopRepository.findAll();
        }

        return workshops.stream().map(this::toResponse).toList();
    }

    // EJERCICIO 16: una página del catálogo, ordenada por fecha.
    // findAll(Pageable) ya viene con JpaRepository: la base solo trae las filas de esa página.
    public WorkshopPageResponse findPage(int page, int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "page debe ser 0 o más y size debe estar entre 1 y 50.");
        }
        Page<Workshop> result = workshopRepository.findAll(
                PageRequest.of(page, size, Sort.by("scheduledAt").ascending()));
        return new WorkshopPageResponse(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    public WorkshopResponse findById(Long id) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Taller no encontrado con id: " + id));
        return toResponse(workshop);
    }

    public WorkshopResponse create(WorkshopRequest request) {
        Workshop workshop = new Workshop(
                request.getTitle(),
                request.getDescription(),
                request.getMentorName(),
                request.getCategory(),
                request.getScheduledAt(),
                request.getMaxCapacity()
        );
        return toResponse(workshopRepository.save(workshop));
    }

    @Transactional
    public WorkshopResponse update(Long id, WorkshopRequest request) {
        Workshop workshop = lockWorkshop(id);
        long enrolled = enrollmentRepository.countByWorkshopId(id);
        if (request.getMaxCapacity() < enrolled) {
            throw new BusinessRuleException("La capacidad máxima no puede ser menor que la cantidad de inscritos.");
        }

        workshop.setTitle(request.getTitle());
        workshop.setDescription(request.getDescription());
        workshop.setMentorName(request.getMentorName());
        workshop.setCategory(request.getCategory());
        workshop.setScheduledAt(request.getScheduledAt());
        workshop.setMaxCapacity(request.getMaxCapacity());

        return toResponse(workshop, enrolled);
    }

    @Transactional
    public WorkshopResponse updateStatus(Long id, WorkshopStatus newStatus) {
        Workshop workshop = lockWorkshop(id);
        workshop.setStatus(newStatus);
        return toResponse(workshop);
    }

    private Workshop lockWorkshop(Long id) {
        return workshopRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Taller no encontrado con id: " + id));
    }

    private WorkshopResponse toResponse(Workshop w) {
        return toResponse(w, enrollmentRepository.countByWorkshopId(w.getId()));
    }

    private WorkshopResponse toResponse(Workshop w, long enrolled) {
        int available = (int) Math.max(0, w.getMaxCapacity() - enrolled);
        return new WorkshopResponse(
                w.getId(), w.getTitle(), w.getDescription(), w.getMentorName(),
                w.getCategory(), w.getScheduledAt(), w.getMaxCapacity(), available, w.getStatus()
        );
    }
}
