package cp.campus.campustech;

import cp.campus.campustech.model.Workshop;
import cp.campus.campustech.repository.WorkshopRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Whole application over HTTP (JWT, roles, error format) against an in-memory database.
 */
@SpringBootTest(
        classes = CampusTechApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:enrollment-api;DB_CLOSE_DELAY=-1",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.config.import="
        })
class EnrollmentApiTest {
    private static final String ADMIN_EMAIL = "admin@campustech.local";
    private static final String ADMIN_PASSWORD = "Admin12345*";
    private static final String USER_PASSWORD = "Clave12345*";

    private final HttpClient client = HttpClient.newHttpClient();

    @Value("${local.server.port}")
    private int port;
    @Autowired
    private WorkshopRepository workshopRepository;

    @Test
    void enrollmentFlowOverHttp() throws Exception {
        long workshopId = workshopRepository.save(new Workshop("Spring", "Intro", "Mentor", "Spring Boot",
                LocalDateTime.of(2027, 2, 18, 15, 30), 1)).getId();
        String admin = login(ADMIN_EMAIL, ADMIN_PASSWORD);
        createUser(admin, "Ana", "ana@campus.test", "USER");
        createUser(admin, "Luis", "luis@campus.test", "USER");
        String ana = login("ana@campus.test", USER_PASSWORD);
        String luis = login("luis@campus.test", USER_PASSWORD);
        String enroll = "/api/workshops/" + workshopId + "/enroll";

        assertThat(call("POST", enroll, null).statusCode()).isEqualTo(401);
        assertThat(call("POST", enroll, admin).statusCode()).isEqualTo(403);
        assertThat(call("GET", "/api/enrollments/my", admin).statusCode()).isEqualTo(403);
        assertThat(call("GET", "/api/workshops/" + workshopId + "/enrollments", ana).statusCode()).isEqualTo(403);

        HttpResponse<String> created = call("POST", enroll, ana);
        assertThat(created.statusCode()).isEqualTo(201);
        assertThat(created.body()).contains("\"enrolledAt\"").contains("\"title\":\"Spring\"")
                .contains("\"status\":\"PROGRAMADO\"");

        HttpResponse<String> duplicate = call("POST", enroll, ana);
        assertThat(duplicate.statusCode()).isEqualTo(409);
        assertThat(duplicate.body()).contains("Ya estás inscrito en este taller.").contains("\"path\"");
        HttpResponse<String> full = call("POST", enroll, luis);
        assertThat(full.statusCode()).isEqualTo(409);
        assertThat(full.body()).contains("El taller ya no tiene cupos disponibles.");
        assertThat(call("POST", "/api/workshops/9999/enroll", ana).statusCode()).isEqualTo(404);

        assertThat(call("GET", "/api/enrollments/my", ana).body()).contains("\"title\":\"Spring\"");
        HttpResponse<String> attendees = call("GET", "/api/workshops/" + workshopId + "/enrollments", admin);
        assertThat(attendees.statusCode()).isEqualTo(200);
        assertThat(attendees.body()).contains("ana@campus.test").doesNotContain("luis@campus.test");

        assertThat(call("DELETE", enroll, luis).statusCode()).isEqualTo(404);
        assertThat(call("DELETE", enroll, ana).statusCode()).isEqualTo(204);
        assertThat(call("GET", "/api/workshops/" + workshopId + "/enrollments", admin).body()).isEqualTo("[]");
        assertThat(call("POST", enroll, luis).statusCode()).isEqualTo(201);
    }

    @Test
    void rejectsCapacityBelowExistingEnrollmentsWithoutSavingOtherChanges() throws Exception {
        LocalDateTime scheduledAt = LocalDateTime.now().plusDays(7).withNano(0);
        long workshopId = workshopRepository.save(new Workshop("Java", "Intro", "Mentor", "Java",
                scheduledAt, 3)).getId();
        String admin = login(ADMIN_EMAIL, ADMIN_PASSWORD);
        createUser(admin, "Laura", "laura@campus.test", "USER");
        createUser(admin, "David", "david@campus.test", "USER");
        String workshopPath = "/api/workshops/" + workshopId;
        assertThat(call("POST", workshopPath + "/enroll", login("laura@campus.test", USER_PASSWORD))
                .statusCode()).isEqualTo(201);
        assertThat(call("POST", workshopPath + "/enroll", login("david@campus.test", USER_PASSWORD))
                .statusCode()).isEqualTo(201);

        String update = """
                {"title":"Java actualizado","description":"Intro","mentorName":"Mentor",
                 "category":"Java","scheduledAt":"%s","maxCapacity":%d}
                """;
        HttpResponse<String> rejected = send("PUT", workshopPath, admin, update.formatted(scheduledAt, 1));
        assertThat(rejected.statusCode()).isEqualTo(409);
        assertThat(rejected.body()).contains("La capacidad máxima no puede ser menor que la cantidad de inscritos.");
        Workshop current = workshopRepository.findById(workshopId).orElseThrow();
        assertThat(current.getTitle()).isEqualTo("Java");
        assertThat(current.getMaxCapacity()).isEqualTo(3);
        assertThat(call("GET", workshopPath + "/enrollments", admin).body())
                .contains("laura@campus.test", "david@campus.test");

        HttpResponse<String> accepted = send("PUT", workshopPath, admin, update.formatted(scheduledAt, 2));
        assertThat(accepted.statusCode()).isEqualTo(200);
        assertThat(accepted.body()).contains("\"maxCapacity\":2", "\"availableSpots\":0");
        assertThat(workshopRepository.findById(workshopId).orElseThrow().getMaxCapacity()).isEqualTo(2);
    }

    private String login(String email, String password) throws Exception {
        HttpResponse<String> response = send("POST", "/api/auth/login", null,
                "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}");
        assertThat(response.statusCode()).isEqualTo(200);
        Matcher token = Pattern.compile("\"token\":\"([^\"]+)\"").matcher(response.body());
        assertThat(token.find()).isTrue();
        return token.group(1);
    }

    private void createUser(String adminToken, String name, String email, String role) throws Exception {
        HttpResponse<String> response = send("POST", "/api/users", adminToken,
                "{\"name\":\"" + name + "\",\"email\":\"" + email + "\",\"password\":\"" + USER_PASSWORD
                        + "\",\"role\":\"" + role + "\"}");
        assertThat(response.statusCode()).isEqualTo(201);
    }

    private HttpResponse<String> call(String method, String path, String token) throws Exception {
        return send(method, path, token, null);
    }

    private HttpResponse<String> send(String method, String path, String token, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body));
        if (body != null) {
            request.header("Content-Type", "application/json");
        }
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
