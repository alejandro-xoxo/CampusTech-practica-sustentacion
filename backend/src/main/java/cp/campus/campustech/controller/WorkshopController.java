package cp.campus.campustech.controller;

import cp.campus.campustech.dto.WorkshopRequest;
import cp.campus.campustech.dto.WorkshopResponse;
import cp.campus.campustech.dto.WorkshopStatusRequest;
import cp.campus.campustech.dto.WorkshopSummaryResponse;
import cp.campus.campustech.model.WorkshopStatus;
import cp.campus.campustech.service.WorkshopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/workshops")
@Tag(name = "Workshops", description = "Workshop catalog management")
@SecurityRequirement(name = "bearerAuth")
public class WorkshopController {

    private final WorkshopService workshopService;

    public WorkshopController(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "List workshops", description = "Returns the catalog. Optional filters: status and category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshop list"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    public ResponseEntity<List<WorkshopResponse>> list(
            @RequestParam(required = false) WorkshopStatus status,
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(workshopService.findAll(status, category));
    }

    // EJERCICIO 1: buscar talleres por mentor.
    // GET /api/workshops/search?mentor=ana. Spring prefiere la ruta fija /search antes que /{id}.
    // El permiso ya existe en SecurityConfig: GET /api/workshops/* es para ADMIN y USER.
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Search workshops by mentor",
            description = "Returns the workshops whose mentor name contains the given text, ignoring case.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching workshops"),
            @ApiResponse(responseCode = "400", description = "Missing mentor parameter"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<List<WorkshopResponse>> searchByMentor(@RequestParam String mentor) {
        return ResponseEntity.ok(workshopService.searchByMentor(mentor));
    }

    // EJERCICIO 3: próximos talleres. GET /api/workshops/upcoming, ADMIN y USER.
    @GetMapping("/upcoming")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Upcoming workshops",
            description = "Scheduled workshops that have not started yet, soonest first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Upcoming workshops"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<List<WorkshopResponse>> upcoming() {
        return ResponseEntity.ok(workshopService.findUpcoming());
    }

    // EJERCICIO 8: talleres con cupo. GET /api/workshops/available, ADMIN y USER.
    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Workshops with seats", description = "Scheduled workshops that still have free seats.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshops with seats"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<List<WorkshopResponse>> available() {
        return ResponseEntity.ok(workshopService.findWithSeats());
    }

    // EJERCICIO 9: resumen por estado. GET /api/workshops/summary, solo ADMIN.
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Workshop summary", description = "ADMIN only. Number of workshops in each status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Summary"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "403", description = "ADMIN only")
    })
    public ResponseEntity<WorkshopSummaryResponse> summary() {
        return ResponseEntity.ok(workshopService.summary());
    }

    // EJERCICIO 12: talleres entre dos fechas, ADMIN y USER.
    // GET /api/workshops/between?from=2027-01-01T00:00:00&to=2027-03-31T23:59:59
    // @DateTimeFormat le dice a Spring cómo leer la fecha del texto. Si viene mal escrita, 400.
    @GetMapping("/between")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Workshops between two dates",
            description = "Dates in ISO format, for example 2027-01-01T00:00:00. Soonest first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshops in the range"),
            @ApiResponse(responseCode = "400", description = "Missing, badly written or reversed dates"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<List<WorkshopResponse>> between(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(workshopService.findBetween(from, to));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "Get workshop by ID",
            description = "Returns a workshop with its current status, capacity and available seats.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshop found"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    public ResponseEntity<WorkshopResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(workshopService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create workshop",
            description = "ADMIN only. Creates a scheduled workshop with a future date and positive capacity.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Workshop created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "403", description = "ADMIN only"),
            // EJERCICIO 11
            @ApiResponse(responseCode = "409", description = "Same title already scheduled at that time")
    })
    public ResponseEntity<WorkshopResponse> create(@Valid @RequestBody WorkshopRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workshopService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update workshop",
            description = "ADMIN only. Updates workshop details and capacity, which must cover existing enrollments.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshop updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "403", description = "ADMIN only"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "Capacity is below the current enrollment count")
    })
    public ResponseEntity<WorkshopResponse> update(@PathVariable Long id, @Valid @RequestBody WorkshopRequest request) {
        return ResponseEntity.ok(workshopService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update workshop status",
            description = "ADMIN only. Changes the status. Only scheduled workshops accept enrollments.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated"),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "403", description = "ADMIN only"),
            @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    public ResponseEntity<WorkshopResponse> updateStatus(@PathVariable Long id,
                                                         @Valid @RequestBody WorkshopStatusRequest request) {
        return ResponseEntity.ok(workshopService.updateStatus(id, request.getStatus()));
    }

    // EJERCICIO 4: eliminar un taller sin inscritos. DELETE /api/workshops/{id}, solo ADMIN.
    // noContent() responde 204: se hizo, pero no hay nada que devolver.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete workshop", description = "ADMIN only. Only workshops without enrollments.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Workshop deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "403", description = "ADMIN only"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "The workshop has enrollments")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        workshopService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
