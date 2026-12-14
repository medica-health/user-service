package com.cdac.user.profile;

import com.cdac.user.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patients")
public class PatientRegistrationController {
    private final PatientProfileService profiles;

    public PatientRegistrationController(PatientProfileService profiles) {
        this.profiles = profiles;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PatientProfileResponse>> create(
            @Valid @RequestBody PatientProfileRequest request) {
        PatientProfileResponse profile = profiles.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Patient profile created", profile));
    }
}
