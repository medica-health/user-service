package com.cdac.user.assignment;

import com.cdac.user.assignment.AssignmentDtos.AssignmentResponse;
import com.cdac.user.assignment.AssignmentDtos.CreateAssignmentRequest;
import com.cdac.user.common.ApiResponse;
import com.cdac.user.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Receptionist-to-doctor assignments under {@code /api/users} (FR-APT-10).
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><th>Method and path</th><th>Who</th></tr>
 *   <tr><td>GET /api/users/admin/assignments?receptionistId=&amp;doctorId=</td><td>ADMIN</td></tr>
 *   <tr><td>POST /api/users/admin/assignments</td><td>ADMIN</td></tr>
 *   <tr><td>DELETE /api/users/admin/assignments/{receptionistId}/{doctorId}</td><td>ADMIN</td></tr>
 *   <tr><td>GET /api/users/me/doctors</td><td>RECEPTIONIST: ids of the doctors they manage</td></tr>
 * </table>
 */
@RestController
@RequestMapping("/api/users")
public class AssignmentController {

    private final AssignmentService service;

    public AssignmentController(AssignmentService service) {
        this.service = service;
    }

    @GetMapping("/admin/assignments")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<AssignmentResponse>> list(@RequestParam(required = false) UUID receptionistId,
                                                      @RequestParam(required = false) UUID doctorId) {
        return ApiResponse.ok("Assignments", service.list(receptionistId, doctorId));
    }

    @PostMapping("/admin/assignments")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AssignmentResponse> assign(@AuthenticationPrincipal Jwt jwt,
                                                  @Valid @RequestBody CreateAssignmentRequest request) {
        return ApiResponse.ok("Receptionist assigned", service.assign(CurrentUser.from(jwt), request));
    }

    @DeleteMapping("/admin/assignments/{receptionistId}/{doctorId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> unassign(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID receptionistId,
                                      @PathVariable UUID doctorId) {
        service.unassign(CurrentUser.from(jwt), receptionistId, doctorId);
        return ApiResponse.ok("Assignment removed", null);
    }

    /** The front desk's doctor picker. Names and specialties come from clinic-doctor-service in the BFF. */
    @GetMapping("/me/doctors")
    @PreAuthorize("hasRole('RECEPTIONIST')")
    public ApiResponse<List<UUID>> myDoctors(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.ok("Assigned doctors", service.doctorIdsFor(CurrentUser.from(jwt).id()));
    }
}
