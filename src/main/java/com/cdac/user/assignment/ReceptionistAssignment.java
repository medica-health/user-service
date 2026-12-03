package com.cdac.user.assignment;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * A receptionist may manage this doctor: book for them, see their calendar, run check-in and
 * add time off (users.receptionist_assignments, FR-APT-10).
 */
@Entity
@Table(name = "receptionist_assignments")
@Getter
@Setter
@NoArgsConstructor
public class ReceptionistAssignment {

    @EmbeddedId
    private Key id;

    /** The admin who created the assignment. */
    @Column(name = "assigned_by")
    private UUID assignedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public ReceptionistAssignment(UUID receptionistId, UUID doctorId, UUID assignedBy) {
        this.id = new Key(receptionistId, doctorId);
        this.assignedBy = assignedBy;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    @Embeddable
    @Getter
    @NoArgsConstructor
    @EqualsAndHashCode
    public static class Key implements Serializable {

        @Column(name = "receptionist_id", nullable = false)
        private UUID receptionistId;

        @Column(name = "doctor_id", nullable = false)
        private UUID doctorId;

        public Key(UUID receptionistId, UUID doctorId) {
            this.receptionistId = receptionistId;
            this.doctorId = doctorId;
        }
    }
}
