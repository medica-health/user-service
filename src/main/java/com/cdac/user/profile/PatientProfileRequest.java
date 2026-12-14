package com.cdac.user.profile;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PatientProfileRequest(
        @Past LocalDate dateOfBirth,
        @Size(max = 40) String phoneNumber,
        @Size(max = 40) String gender,
        @Size(max = 200) String addressLine1,
        @Size(max = 200) String addressLine2,
        @Size(max = 100) String city,
        @Size(max = 100) String state,
        @Size(max = 24) String postalCode,
        @Size(max = 100) String country,
        @Size(max = 160) String emergencyContactName,
        @Size(max = 40) String emergencyContactPhone,
        @DecimalMin("-90.0") @DecimalMax("90.0") Double lat,
        @DecimalMin("-180.0") @DecimalMax("180.0") Double lng) {
}
