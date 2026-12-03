package com.cdac.user.assignment;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

/** Request and response bodies for receptionist-to-doctor assignments. */
public final class AssignmentDtos {

    private AssignmentDtos() {
    }

    /** {@code POST /api/users/admin/assignments} body. */
    public record CreateAssignmentRequest(@NotNull UUID receptionistId, @NotNull UUID doctorId) {
    }

    /** One assignment, with names from auth-service so the admin table is readable. */
    public record AssignmentResponse(
            UUID receptionistId,
            String receptionistName,
            UUID doctorId,
            String doctorName,
            UUID assignedBy,
            Instant createdAt) {
    }
}
