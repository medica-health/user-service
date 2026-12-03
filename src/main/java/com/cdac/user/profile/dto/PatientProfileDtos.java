package com.cdac.user.profile.dto;

import com.cdac.user.profile.PatientProfile.Gender;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

/** Request and response bodies for the patient profile endpoints. */
public final class PatientProfileDtos {

    private PatientProfileDtos() {
    }

    /**
     * {@code PUT /api/patients/me/profile} body (FR-PAT-1, 2). Every field is optional; a null clears it.
     * {@code lat}/{@code lng} must be sent together.
     */
    public record UpdateProfileRequest(
            @Past LocalDate dateOfBirth,
            Gender gender,
            @Pattern(regexp = "^(A|B|AB|O)[+-]$", message = "must be one of A+, A-, B+, B-, AB+, AB-, O+, O-")
            String bloodGroup,
            @Size(max = 2000) String allergies,
            @Size(max = 2000) String chronicConditions,
            @Size(max = 255) String addressLine,
            @Size(max = 100) String city,
            @Size(max = 100) String state,
            @Pattern(regexp = "^[0-9]{6}$", message = "must be a 6-digit pincode") String pincode,
            @DecimalMin("-90") @DecimalMax("90") Double lat,
            @DecimalMin("-180") @DecimalMax("180") Double lng,
            @Size(max = 150) String emergencyContactName,
            @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "must be a phone number") String emergencyContactPhone) {
    }

    /** The full profile, for the patient themselves and admins. */
    public record ProfileResponse(
            UUID userId,
            LocalDate dateOfBirth,
            Gender gender,
            String bloodGroup,
            String allergies,
            String chronicConditions,
            String addressLine,
            String city,
            String state,
            String pincode,
            Double lat,
            Double lng,
            String emergencyContactName,
            String emergencyContactPhone) {
    }

    /**
     * What a treating doctor sees on the consultation screen (FR-RX-3): identity from auth-service
     * plus the medical fields. No address or emergency contact.
     */
    public record PatientSummaryResponse(
            UUID id,
            String fullName,
            String email,
            String phone,
            LocalDate dateOfBirth,
            Integer age,
            Gender gender,
            String bloodGroup,
            String allergies,
            String chronicConditions) {
    }

    /** Front-desk lookup result (FR-PAT-4): enough to confirm identity and book. */
    public record PatientLookupResponse(
            UUID id,
            String fullName,
            String email,
            String phone,
            LocalDate dateOfBirth) {
    }
}
