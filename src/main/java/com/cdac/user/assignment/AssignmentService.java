package com.cdac.user.assignment;

import com.cdac.user.assignment.AssignmentDtos.AssignmentResponse;
import com.cdac.user.assignment.AssignmentDtos.CreateAssignmentRequest;
import com.cdac.user.client.AuthServiceClient;
import com.cdac.user.common.ApiException;
import com.cdac.user.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Receptionist-to-doctor assignments (FR-APT-10). Other services ask "may this receptionist manage
 * this doctor?" through {@link #isAssigned} (internal API), so this is the single source of truth.
 */
@Service
public class AssignmentService {

    private final ReceptionistAssignmentRepository assignments;
    private final AuthServiceClient auth;

    public AssignmentService(ReceptionistAssignmentRepository assignments, AuthServiceClient auth) {
        this.assignments = assignments;
        this.auth = auth;
    }

    /**
     * Admin list, optionally filtered by receptionist or doctor.
     *
     * <p>TODO: query by whichever filter is given (or all), then fetch names in one
     * {@code auth.findUsers(ids)} call and map to {@link AssignmentResponse}, newest first.
     */
    public List<AssignmentResponse> list(UUID receptionistId, UUID doctorId) {
        throw ApiException.notImplemented("FR-APT-10");
    }

    /**
     * Assign a receptionist to a doctor.
     *
     * <p>TODO:
     * <ol>
     *   <li>{@code auth.findUsers([receptionistId, doctorId])}: 400 unless the first is an enabled
     *       RECEPTIONIST and the second a DOCTOR.</li>
     *   <li>Already assigned: 409 "This receptionist is already assigned to this doctor".</li>
     *   <li>Save with {@code assignedBy = admin.id()}; return 201 with the new row.</li>
     *   <li>Audit: "ASSIGNMENT_CREATED" through appointment-service's internal audit endpoint (FR-ADM-3).</li>
     * </ol>
     */
    @Transactional
    public AssignmentResponse assign(CurrentUser admin, CreateAssignmentRequest request) {
        throw ApiException.notImplemented("FR-APT-10");
    }

    /**
     * Remove an assignment. 404 if it doesn't exist. Upcoming appointments the receptionist booked
     * stay as they are.
     *
     * <p>TODO: delete by key; audit "ASSIGNMENT_REMOVED".
     */
    @Transactional
    public void unassign(CurrentUser admin, UUID receptionistId, UUID doctorId) {
        throw ApiException.notImplemented("FR-APT-10");
    }

    /** Doctor ids a receptionist may manage. Used by {@code GET /api/users/me/doctors} and internally. */
    public List<UUID> doctorIdsFor(UUID receptionistId) {
        return assignments.findByIdReceptionistId(receptionistId).stream()
                .map(a -> a.getId().getDoctorId())
                .toList();
    }

    /** May this receptionist manage this doctor? */
    public boolean isAssigned(UUID receptionistId, UUID doctorId) {
        return assignments.existsByIdReceptionistIdAndIdDoctorId(receptionistId, doctorId);
    }
}
