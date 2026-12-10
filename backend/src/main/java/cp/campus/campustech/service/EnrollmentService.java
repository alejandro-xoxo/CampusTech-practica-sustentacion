package cp.campus.campustech.service;

import cp.campus.campustech.dto.AttendeeResponse;
import cp.campus.campustech.dto.EnrollmentResponse;
import cp.campus.campustech.exception.BusinessRuleException;
import cp.campus.campustech.exception.ResourceNotFoundException;
import cp.campus.campustech.model.Enrollment;
import cp.campus.campustech.model.User;
import cp.campus.campustech.model.Workshop;
import cp.campus.campustech.model.WorkshopStatus;
import cp.campus.campustech.repository.EnrollmentRepository;
import cp.campus.campustech.repository.UserRepository;
import cp.campus.campustech.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class EnrollmentService {
    private static final ZoneId COLOMBIA = ZoneId.of("America/Bogota");
    // EJERCICIO 10: máximo de inscripciones en talleres programados por usuario.
    private static final int MAX_ACTIVE_ENROLLMENTS = 3;
    // EJERCICIO 13: horas mínimas antes del taller para poder cancelar.
    private static final int CANCEL_LIMIT_HOURS = 24;

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final WorkshopRepository workshopRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, UserRepository userRepository,
                             WorkshopRepository workshopRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.workshopRepository = workshopRepository;
    }

    /**
     * Enrolls the authenticated user. The workshop row is locked until the transaction ends, so two
     * requests for the last seat run one after the other and the second one sees the seat taken.
     */
    @Transactional
    public EnrollmentResponse enroll(String userEmail, Long workshopId) {
        Workshop workshop = lockWorkshop(workshopId);
        if (workshop.getStatus() != WorkshopStatus.PROGRAMADO) {
            throw new BusinessRuleException("El taller ya no admite inscripciones.");
        }

        User user = findUser(userEmail);
        if (enrollmentRepository.existsByUserIdAndWorkshopId(user.getId(), workshopId)) {
            throw new BusinessRuleException("Ya estás inscrito en este taller.");
        }
        // EJERCICIO 10: regla nueva, va con las demás y también responde 409.
        if (enrollmentRepository.countByUserIdAndWorkshopStatus(user.getId(), WorkshopStatus.PROGRAMADO)
                >= MAX_ACTIVE_ENROLLMENTS) {
            throw new BusinessRuleException("Ya tienes " + MAX_ACTIVE_ENROLLMENTS
                    + " inscripciones activas. Cancela una para inscribirte en otro taller.");
        }
        if (enrollmentRepository.countByWorkshopId(workshopId) >= workshop.getMaxCapacity()) {
            throw new BusinessRuleException("El taller ya no tiene cupos disponibles.");
        }

        Enrollment enrollment = new Enrollment(user, workshop, LocalDateTime.now(COLOMBIA));
        return EnrollmentResponse.from(enrollmentRepository.saveAndFlush(enrollment));
    }

    /**
     * Cancels the enrollment of the authenticated user. Seats are counted from the enrollments, so
     * deleting the row frees the seat.
     */
    @Transactional
    public void cancel(String userEmail, Long workshopId) {
        Workshop workshop = lockWorkshop(workshopId);
        if (workshop.getStatus() != WorkshopStatus.PROGRAMADO) {
            throw new BusinessRuleException("Solo puedes cancelar la inscripción de un taller programado.");
        }
        // EJERCICIO 13: después del límite ya no se puede cancelar: 409.
        LocalDateTime limit = workshop.getScheduledAt().minusHours(CANCEL_LIMIT_HOURS);
        if (LocalDateTime.now(COLOMBIA).isAfter(limit)) {
            throw new BusinessRuleException("Solo puedes cancelar hasta " + CANCEL_LIMIT_HOURS
                    + " horas antes del taller.");
        }

        User user = findUser(userEmail);
        Enrollment enrollment = enrollmentRepository.findByUserIdAndWorkshopId(user.getId(), workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("No estás inscrito en este taller."));
        enrollmentRepository.delete(enrollment);
        enrollmentRepository.flush();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findMine(String userEmail) {
        User user = findUser(userEmail);
        return enrollmentRepository.findByUserIdWithWorkshop(user.getId()).stream()
                .map(EnrollmentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AttendeeResponse> findAttendees(Long workshopId) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("El taller solicitado no existe.");
        }
        return enrollmentRepository.findByWorkshopIdWithUser(workshopId).stream()
                .map(AttendeeResponse::from)
                .toList();
    }

    private Workshop lockWorkshop(Long workshopId) {
        return workshopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("El taller solicitado no existe."));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario de la sesión."));
    }
}
