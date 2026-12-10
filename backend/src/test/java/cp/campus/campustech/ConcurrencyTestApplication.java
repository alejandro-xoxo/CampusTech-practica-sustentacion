package cp.campus.campustech;

import cp.campus.campustech.service.EnrollmentService;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * Minimal context for database tests: JPA scans this package, and only the enrollment service is loaded.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@Import(EnrollmentService.class)
public class ConcurrencyTestApplication {
}
