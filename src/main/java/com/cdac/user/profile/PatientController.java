package com.cdac.user.profile;

import com.cdac.user.common.ApiResponse;
import com.cdac.user.common.ApiException;
import com.cdac.user.common.CurrentUser;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patients/me/profile")
public class PatientController {
    private final PatientProfileService profiles;
    private final boolean authenticationRequired;
    private final UUID devUserId;

    public PatientController(
            PatientProfileService profiles,
            @Value("${app.security.authentication-required:true}") boolean authenticationRequired,
            @Value("${app.dev-user-id}") UUID devUserId) {
        this.profiles = profiles;
        this.authenticationRequired = authenticationRequired;
        this.devUserId = devUserId;
    }

    @GetMapping
    public ApiResponse<PatientProfileResponse> get(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(name = "X-Demo-User-Id", required = false) String demoUserId) {
        return ApiResponse.ok("Patient profile", profiles.get(profileUserId(jwt, demoUserId)));
    }

    @PutMapping
    public ApiResponse<PatientProfileResponse> update(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(name = "X-Demo-User-Id", required = false) String demoUserId,
            @Valid @RequestBody PatientProfileRequest request) {
        return ApiResponse.ok("Patient profile updated",
                profiles.update(profileUserId(jwt, demoUserId), request));
    }

    private UUID profileUserId(Jwt jwt, String demoUserId) {
        if (jwt == null && !authenticationRequired) {
            if (demoUserId != null) {
                try {
                    return UUID.fromString(demoUserId);
                } catch (IllegalArgumentException exception) {
                    throw ApiException.badRequest("X-Demo-User-Id must be a UUID");
                }
            }
            return devUserId;
        }
        if (jwt == null) {
            throw ApiException.unauthorized("Authentication is required");
        }
        return CurrentUser.from(jwt).id();
    }
}
