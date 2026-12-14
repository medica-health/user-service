package com.cdac.user.profile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

import com.cdac.user.common.ApiException;
import java.time.Year;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatientProfileServiceTest {
    @Mock
    private PatientProfileRepository profiles;

    private PatientProfileService service;

    @BeforeEach
    void setUp() {
        service = new PatientProfileService(profiles);
    }

    @Test
    void getCreatesAnEmptyProfileForFirstUse() {
        UUID userId = UUID.randomUUID();
        when(profiles.findById(userId)).thenReturn(Optional.empty());
        when(profiles.save(org.mockito.ArgumentMatchers.any(PatientProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PatientProfileResponse response = service.get(userId);

        assertThat(response.userId()).isEqualTo(userId);
        assertThat(response.lat()).isNull();
        assertThat(response.lng()).isNull();
        verify(profiles).save(org.mockito.ArgumentMatchers.any(PatientProfile.class));
    }

    @Test
    void updateRejectsHalfOfCoordinatePair() {
        PatientProfileRequest request = new PatientProfileRequest(
                null, null, null, null, null, null, null, null, null, null, null, 12.5, null);

        assertThatThrownBy(() -> service.update(UUID.randomUUID(), request))
                .isInstanceOf(ApiException.class)
                .hasMessage("lat and lng must be provided together");
    }

    @Test
    void updateAllowsClearingCoordinates() {
        UUID userId = UUID.randomUUID();
        PatientProfile existing = new PatientProfile(userId);
        existing.setLocation(new com.cdac.user.common.GeoPoint(12.5, 77.5));
        when(profiles.findById(userId)).thenReturn(Optional.of(existing));
        when(profiles.save(existing)).thenReturn(existing);
        PatientProfileRequest request = new PatientProfileRequest(
                null, null, null, null, null, null, null, null, null, null, null, null, null);

        PatientProfileResponse response = service.update(userId, request);

        assertThat(response.lat()).isNull();
        assertThat(response.lng()).isNull();
    }

    @Test
    void updateAssignsPatientIdWhenPhoneNumberBecomesAvailable() {
        UUID userId = UUID.randomUUID();
        PatientProfile existing = new PatientProfile(userId);
        when(profiles.findById(userId)).thenReturn(Optional.of(existing));
        when(profiles.nextPatientIdSequence()).thenReturn(7L);
        when(profiles.save(existing)).thenReturn(existing);
        PatientProfileRequest request = new PatientProfileRequest(
                null, "9458126283", null, null, null, null, null, null, null, null, null, null, null);

        PatientProfileResponse response = service.update(userId, request);

        assertThat(response.userId()).isEqualTo(userId);
        assertThat(response.patientId()).isEqualTo(Year.now() + "6283" + "00007");
    }

    @Test
    void createGeneratesUuidAndFormattedPatientId() {
        when(profiles.nextPatientIdSequence()).thenReturn(11L);
        when(profiles.save(org.mockito.ArgumentMatchers.any(PatientProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PatientProfileRequest request = new PatientProfileRequest(
                null, "9458126283", null, null, null, null, null, null, null, null, null, null, null);

        PatientProfileResponse response = service.create(request);

        assertThat(response.userId()).isNotNull();
        assertThat(response.patientId()).isEqualTo(Year.now() + "6283" + "00011");
    }

    @Test
    void createRequiresAtLeastFourPhoneDigits() {
        PatientProfileRequest request = new PatientProfileRequest(
                null, "12", null, null, null, null, null, null, null, null, null, null, null);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ApiException.class)
                .hasMessage("phoneNumber must contain at least four digits");
        verify(profiles, never()).nextPatientIdSequence();
    }
}
