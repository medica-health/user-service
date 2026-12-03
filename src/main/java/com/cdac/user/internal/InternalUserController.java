package com.cdac.user.internal;

import com.cdac.user.assignment.AssignmentService;
import com.cdac.user.common.ApiException;
import com.cdac.user.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service-to-service endpoints. Require {@code X-Api-Key: <API_KEY>} ({@link InternalApiConfig});
 * the gateway never routes {@code /api/internal/**}.
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><th>Method and path</th><th>Called by</th><th>Returns</th></tr>
 *   <tr><td>GET /api/internal/assignments/check?receptionistId=&amp;doctorId=</td>
 *       <td>appointment-, clinic-doctor-service</td><td>{@code { assigned: boolean }}</td></tr>
 *   <tr><td>GET /api/internal/receptionists/{id}/doctors</td>
 *       <td>appointment-service (calendar, today's list)</td><td>doctor ids</td></tr>
 *   <tr><td>GET /api/internal/patients/{id}/location</td>
 *       <td>clinic-doctor-service (default "near me" centre)</td><td>{@code { lat, lng }} or 404</td></tr>
 * </table>
 */
@RestController
@RequestMapping("/api/internal")
public class InternalUserController {

    private final AssignmentService assignments;

    public InternalUserController(AssignmentService assignments) {
        this.assignments = assignments;
    }

    @GetMapping("/assignments/check")
    public ApiResponse<Map<String, Boolean>> isAssigned(@RequestParam UUID receptionistId,
                                                        @RequestParam UUID doctorId) {
        return ApiResponse.ok("Assignment", Map.of("assigned", assignments.isAssigned(receptionistId, doctorId)));
    }

    @GetMapping("/receptionists/{id}/doctors")
    public ApiResponse<List<UUID>> doctorsOf(@PathVariable UUID id) {
        return ApiResponse.ok("Assigned doctors", assignments.doctorIdsFor(id));
    }

    /**
     * FR-PAT-2: the patient's saved location, the default centre for "near me" search.
     *
     * <p>TODO: {@code profiles.findById(id)} and {@code GeoPoints.lat/lng(profile.getLocation())}; 404 if none is saved.
     */
    @GetMapping("/patients/{id}/location")
    public ApiResponse<Map<String, Double>> patientLocation(@PathVariable UUID id) {
        throw ApiException.notImplemented("FR-PAT-2");
    }
}
