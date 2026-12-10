package cp.campus.campustech.controller;

import cp.campus.campustech.dto.WorkshopPageResponse;
import cp.campus.campustech.dto.WorkshopRequest;
import cp.campus.campustech.dto.WorkshopResponse;
import cp.campus.campustech.dto.WorkshopStatusRequest;
import cp.campus.campustech.model.WorkshopStatus;
import cp.campus.campustech.service.WorkshopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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

    // EJERCICIO 16: catálogo por páginas. GET /api/workshops/page?page=0&size=5
    // Spring prefiere la ruta fija /page antes que /{id}.
    // El permiso ya existe en SecurityConfig: GET /api/workshops/* es para ADMIN y USER.
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @Operation(summary = "List workshops by page",
            description = "Returns one page of the catalog, ordered by date. The first page is 0.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "One page of workshops"),
            @ApiResponse(responseCode = "400", description = "Invalid page or size"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    public ResponseEntity<WorkshopPageResponse> findPage(@RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(workshopService.findPage(page, size));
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
            @ApiResponse(responseCode = "403", description = "ADMIN only")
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
}
