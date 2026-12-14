package com.cdac.user.profile;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PatientProfileRepository extends JpaRepository<PatientProfile, UUID> {
    @Query(value = "SELECT nextval('users.patient_id_seq')", nativeQuery = true)
    long nextPatientIdSequence();
}
