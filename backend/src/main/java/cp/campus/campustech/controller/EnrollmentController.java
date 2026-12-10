package cp.campus.campustech.controller;

import cp.campus.campustech.dto.AttendeeResponse;
import cp.campus.campustech.dto.EnrollmentResponse;
import cp.campus.campustech.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Enrollments", description = "Workshop enrollments, seats and attendees")
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/workshops/{workshopId}/enroll")
    @Operation(summary = "Enroll in a workshop",
            description = "Enrolls the authenticated user. The workshop must be PROGRAMADO, have free seats "
                    + "and the user must not be enrolled already.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Enrollment created"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only users with the USER role can enroll"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "Workshop full, not PROGRAMADO or already enrolled")
    })
    public ResponseEntity<EnrollmentResponse> enroll(@PathVariable Long workshopId,
                                                     Authentication authentication) {
        EnrollmentResponse enrollment = enrollmentService.enroll(authentication.getName(), workshopId);
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollment);
    }

    @DeleteMapping("/workshops/{workshopId}/enroll")
    @Operation(summary = "Cancel an enrollment",
            description = "Cancels the enrollment of the authenticated user and frees the seat. "
                    + "The workshop must still be PROGRAMADO.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Enrollment cancelled"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only users with the USER role can cancel"),
            @ApiResponse(responseCode = "404", description = "Workshop or enrollment not found"),
            @ApiResponse(responseCode = "409", description = "Workshop is no longer PROGRAMADO")
    })
    public ResponseEntity<Void> cancel(@PathVariable Long workshopId, Authentication authentication) {
        enrollmentService.cancel(authentication.getName(), workshopId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/enrollments/my")
    @Operation(summary = "List my enrollments",
            description = "Returns the enrollments of the authenticated user, newest first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enrollments of the user"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only users with the USER role can list them")
    })
    public ResponseEntity<List<EnrollmentResponse>> findMine(Authentication authentication) {
        return ResponseEntity.ok(enrollmentService.findMine(authentication.getName()));
    }

    @GetMapping("/workshops/{workshopId}/enrollments")
    @Operation(summary = "List workshop attendees",
            description = "Returns the users enrolled in a workshop, in enrollment order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Attendees of the workshop"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only administrators can list attendees"),
            @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    public ResponseEntity<List<AttendeeResponse>> findAttendees(@PathVariable Long workshopId) {
        return ResponseEntity.ok(enrollmentService.findAttendees(workshopId));
    }

    // EJERCICIO 18: el ADMIN quita a un inscrito. DELETE /api/workshops/{workshopId}/enrollments/{userId}
    @DeleteMapping("/workshops/{workshopId}/enrollments/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove an attendee",
            description = "ADMIN only. Removes a user from a scheduled workshop and frees the seat.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Attendee removed"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Only administrators can remove attendees"),
            @ApiResponse(responseCode = "404", description = "Workshop not found or user not enrolled"),
            @ApiResponse(responseCode = "409", description = "Workshop is no longer PROGRAMADO")
    })
    public ResponseEntity<Void> removeAttendee(@PathVariable Long workshopId, @PathVariable Long userId) {
        enrollmentService.removeAttendee(workshopId, userId);
        return ResponseEntity.noContent().build();
    }
}
