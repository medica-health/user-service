package com.cdac.user.internal;

import com.cdac.user.common.ApiResponse;
import com.cdac.user.common.InternalApiKey;
import com.cdac.user.profile.PatientLocationResponse;
import com.cdac.user.profile.PatientProfileService;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/internal/patients")
public class InternalUserController {
    private final PatientProfileService profiles;
    private final InternalApiKey internalApiKey;

    public InternalUserController(PatientProfileService profiles, InternalApiKey internalApiKey) {
        this.profiles = profiles;
        this.internalApiKey = internalApiKey;
    }

    @GetMapping("/{id}/location")
    public ApiResponse<PatientLocationResponse> getLocation(
            @PathVariable UUID id,
            @RequestHeader(name = "X-Api-Key", required = false) String apiKey) {
        internalApiKey.requireValid(apiKey);
        return ApiResponse.ok("Patient location", profiles.getLocation(id));
    }
}
