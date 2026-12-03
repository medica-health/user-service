package com.cdac.user.assignment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReceptionistAssignmentRepository
        extends JpaRepository<ReceptionistAssignment, ReceptionistAssignment.Key> {

    List<ReceptionistAssignment> findByIdReceptionistId(UUID receptionistId);

    List<ReceptionistAssignment> findByIdDoctorId(UUID doctorId);

    boolean existsByIdReceptionistIdAndIdDoctorId(UUID receptionistId, UUID doctorId);
}
