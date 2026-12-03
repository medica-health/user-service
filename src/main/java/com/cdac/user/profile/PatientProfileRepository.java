package com.cdac.user.profile;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Patient profiles. {@code location} is a mapped JTS point (Hibernate Spatial), so {@code save()} covers it. */
public interface PatientProfileRepository extends JpaRepository<PatientProfile, UUID> {

}
