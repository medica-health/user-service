package com.cdac.user.profile;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cdac.user.common.ApiExceptionHandler;
import com.cdac.user.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PatientRegistrationController.class)
@TestPropertySource(properties = {
        "app.jwt.secret=local-only-insecure-jwt-secret-change-me-32",
        "app.jwt.issuer=cdac-auth",
        "app.jwt.audience=cdac-api",
        "app.internal-api-key=local-dev-internal-api-key",
        "app.security.authentication-required=true"
})
@org.springframework.context.annotation.Import({SecurityConfig.class, ApiExceptionHandler.class})
class PatientRegistrationControllerSecurityTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientProfileService profiles;

    @Test
    void addPatientIsDisabledWhenAuthenticationIsRequired() throws Exception {
        mockMvc.perform(post("/api/patients")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phoneNumber\":\"1234\"}"))
                .andExpect(status().isForbidden());
    }
}
