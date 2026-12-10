package cp.campus.campustech.service;

import cp.campus.campustech.exception.BusinessRuleException;
import cp.campus.campustech.model.Role;
import cp.campus.campustech.model.User;
import cp.campus.campustech.model.Workshop;
import cp.campus.campustech.repository.EnrollmentRepository;
import cp.campus.campustech.repository.UserRepository;
import cp.campus.campustech.repository.WorkshopRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Real transactions against an in-memory database: two users ask for the last seat at the same time.
 */
@SpringBootTest(
        classes = cp.campus.campustech.ConcurrencyTestApplication.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:enrollments;DB_CLOSE_DELAY=-1",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.config.import="
        })
class EnrollmentConcurrencyTest {

    @Autowired
    private EnrollmentService service;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private WorkshopRepository workshopRepository;

    @Test
    void twoRequestsForTheLastSeatCreateOnlyOneEnrollment() throws Exception {
        Workshop workshop = workshopRepository.save(new Workshop("Spring", "Intro", "Mentor", "Spring Boot",
                LocalDateTime.of(2027, 2, 18, 15, 30), 1));
        List<String> emails = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            String email = "user" + i + "@campus.test";
            userRepository.save(new User("User " + i, email, "hash", Role.USER));
            emails.add(email);
        }

        ExecutorService pool = Executors.newFixedThreadPool(emails.size());
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        for (String email : emails) {
            Callable<Boolean> request = () -> {
                start.await();
                try {
                    service.enroll(email, workshop.getId());
                    return true;
                } catch (BusinessRuleException full) {
                    return false;
                }
            };
            results.add(pool.submit(request));
        }
        start.countDown();

        long successes = 0;
        for (Future<Boolean> result : results) {
            if (result.get()) {
                successes++;
            }
        }
        pool.shutdown();

        assertThat(successes).isEqualTo(1);
        assertThat(enrollmentRepository.countByWorkshopId(workshop.getId())).isEqualTo(1);
    }

    @Test
    void cancellingFreesTheSeatAndAttendeesFollow() {
        Workshop workshop = workshopRepository.save(new Workshop("Git", "Intro", "Mentor", "Git",
                LocalDateTime.of(2027, 3, 1, 9, 0), 1));
        userRepository.save(new User("Ana", "ana@campus.test", "hash", Role.USER));
        userRepository.save(new User("Luis", "luis@campus.test", "hash", Role.USER));

        service.enroll("ana@campus.test", workshop.getId());
        assertThat(service.findAttendees(workshop.getId())).extracting("email").containsExactly("ana@campus.test");

        service.cancel("ana@campus.test", workshop.getId());
        assertThat(service.findAttendees(workshop.getId())).isEmpty();

        service.enroll("luis@campus.test", workshop.getId());
        assertThat(service.findAttendees(workshop.getId())).extracting("email").containsExactly("luis@campus.test");
    }
}
