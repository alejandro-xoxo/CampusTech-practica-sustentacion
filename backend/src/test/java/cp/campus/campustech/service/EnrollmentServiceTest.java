package cp.campus.campustech.service;

import cp.campus.campustech.dto.EnrollmentResponse;
import cp.campus.campustech.exception.BusinessRuleException;
import cp.campus.campustech.exception.ResourceNotFoundException;
import cp.campus.campustech.model.Enrollment;
import cp.campus.campustech.model.Role;
import cp.campus.campustech.model.User;
import cp.campus.campustech.model.Workshop;
import cp.campus.campustech.model.WorkshopStatus;
import cp.campus.campustech.repository.EnrollmentRepository;
import cp.campus.campustech.repository.UserRepository;
import cp.campus.campustech.repository.WorkshopRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EnrollmentServiceTest {
    private static final String EMAIL = "ana@campus.test";

    private final EnrollmentRepository enrollmentRepository = mock(EnrollmentRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final WorkshopRepository workshopRepository = mock(WorkshopRepository.class);
    private final EnrollmentService service = new EnrollmentService(
            enrollmentRepository, userRepository, workshopRepository);

    private User user;
    private Workshop workshop;

    @BeforeEach
    void setUp() {
        user = new User("Ana", EMAIL, "hash", Role.USER);
        ReflectionTestUtils.setField(user, "id", 1L);
        workshop = new Workshop("Spring", "Intro", "Mentor", "Spring Boot",
                LocalDateTime.of(2027, 2, 18, 15, 30), 2);
        ReflectionTestUtils.setField(workshop, "id", 10L);
        when(workshopRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(workshop));
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(enrollmentRepository.saveAndFlush(any(Enrollment.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void enrollsWhenSeatsAreFree() {
        when(enrollmentRepository.countByWorkshopId(10L)).thenReturn(1L);

        EnrollmentResponse response = service.enroll(EMAIL, 10L);

        assertThat(response.workshop().id()).isEqualTo(10L);
        assertThat(response.enrolledAt()).isNotNull();
    }

    @Test
    void rejectsDuplicateEnrollment() {
        when(enrollmentRepository.existsByUserIdAndWorkshopId(1L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> service.enroll(EMAIL, 10L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Ya estás inscrito en este taller.");
        verify(enrollmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsFullWorkshop() {
        when(enrollmentRepository.countByWorkshopId(10L)).thenReturn(2L);

        assertThatThrownBy(() -> service.enroll(EMAIL, 10L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("El taller ya no tiene cupos disponibles.");
        verify(enrollmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsEnrollmentWhenWorkshopIsNotScheduled() {
        for (WorkshopStatus status : new WorkshopStatus[]{
                WorkshopStatus.EN_CURSO, WorkshopStatus.FINALIZADO, WorkshopStatus.CANCELADO}) {
            ReflectionTestUtils.setField(workshop, "status", status);

            assertThatThrownBy(() -> service.enroll(EMAIL, 10L))
                    .isInstanceOf(BusinessRuleException.class)
                    .hasMessage("El taller ya no admite inscripciones.");
        }
        verify(enrollmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsUnknownWorkshop() {
        assertThatThrownBy(() -> service.enroll(EMAIL, 99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void cancelDeletesTheEnrollment() {
        Enrollment enrollment = new Enrollment(user, workshop, LocalDateTime.now());
        when(enrollmentRepository.findByUserIdAndWorkshopId(1L, 10L)).thenReturn(Optional.of(enrollment));

        service.cancel(EMAIL, 10L);

        verify(enrollmentRepository).delete(enrollment);
    }

    @Test
    void cancelFailsWhenNotEnrolled() {
        when(enrollmentRepository.findByUserIdAndWorkshopId(eq(1L), eq(10L))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancel(EMAIL, 10L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void cancelFailsOnceTheWorkshopLeftScheduled() {
        ReflectionTestUtils.setField(workshop, "status", WorkshopStatus.EN_CURSO);

        assertThatThrownBy(() -> service.cancel(EMAIL, 10L)).isInstanceOf(BusinessRuleException.class);
        verify(enrollmentRepository, never()).delete(any());
    }

    @Test
    void attendeesOfUnknownWorkshopIsNotFound() {
        when(workshopRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.findAttendees(99L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
