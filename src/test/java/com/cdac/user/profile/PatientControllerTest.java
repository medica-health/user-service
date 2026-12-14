package com.cdac.user.profile;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cdac.user.common.ApiExceptionHandler;
import com.cdac.user.config.SecurityConfig;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PatientController.class)
@TestPropertySource(properties = {
        "app.jwt.secret=local-only-insecure-jwt-secret-change-me-32",
        "app.jwt.issuer=cdac-auth",
        "app.jwt.audience=cdac-api",
        "app.internal-api-key=local-dev-internal-api-key"
})
@org.springframework.context.annotation.Import({SecurityConfig.class, ApiExceptionHandler.class})
class PatientControllerTest {
    private static final UUID USER_ID = UUID.fromString("a560e7c2-e64c-4c93-b9d9-8262a30bfb1e");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientProfileService profiles;

    @Test
    void patientCanReadTheirProfile() throws Exception {
        when(profiles.get(USER_ID)).thenReturn(emptyProfile());

        mockMvc.perform(get("/api/patients/me/profile")
                        .with(jwt().jwt(token -> token.subject(USER_ID.toString()))
                                .authorities(() -> "ROLE_PATIENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(USER_ID.toString()));

        verify(profiles).get(USER_ID);
    }

    @Test
    void patientCanUpdateTheirProfile() throws Exception {
        when(profiles.update(org.mockito.ArgumentMatchers.eq(USER_ID),
                org.mockito.ArgumentMatchers.any(PatientProfileRequest.class)))
                .thenReturn(emptyProfile());

        mockMvc.perform(put("/api/patients/me/profile")
                        .with(jwt().jwt(token -> token.subject(USER_ID.toString()))
                                .authorities(() -> "ROLE_PATIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"city\":\"Bengaluru\",\"lat\":12.9,\"lng\":77.5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Patient profile updated"));

        verify(profiles).update(org.mockito.ArgumentMatchers.eq(USER_ID),
                org.mockito.ArgumentMatchers.any(PatientProfileRequest.class));
    }

    @Test
    void doctorCannotReadPatientProfile() throws Exception {
        mockMvc.perform(get("/api/patients/me/profile")
                        .with(jwt().jwt(token -> token.subject(USER_ID.toString()))
                                .authorities(() -> "ROLE_DOCTOR")))
                .andExpect(status().isForbidden());
    }

    private PatientProfileResponse emptyProfile() {
        return new PatientProfileResponse(
                USER_ID, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
    }
}
