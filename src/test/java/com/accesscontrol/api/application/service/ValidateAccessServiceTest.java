package com.accesscontrol.api.application.service;

import com.accesscontrol.api.application.port.out.AccessLogCommandPort;
import com.accesscontrol.api.application.port.out.CredentialQueryPort;
import com.accesscontrol.api.application.port.out.DeviceQueryPort;
import com.accesscontrol.api.application.port.out.ZonePermissionQueryPort;
import com.accesscontrol.api.domain.enums.DenialReason;
import com.accesscontrol.api.domain.enums.PortfolioStatus;
import com.accesscontrol.api.domain.model.AccessAttempt;
import com.accesscontrol.api.domain.model.AccessValidationResult;
import com.accesscontrol.api.domain.model.CredentialContext;
import com.accesscontrol.api.domain.model.DeviceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidateAccessServiceTest {

    private static final String UID = "04A1B2C3D4E5F6";
    private static final String DEVICE_ID = "GYM-001";
    private static final UUID CONJUNTO_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID CREDENTIAL_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DEVICE_UUID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID ZONE_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
    private static final UUID RESIDENT_ID = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
    private static final UUID APARTMENT_ID = UUID.fromString("dddddddd-dddd-dddd-dddd-dddddddddddd");

    @Mock
    private CredentialQueryPort credentialQueryPort;

    @Mock
    private DeviceQueryPort deviceQueryPort;

    @Mock
    private ZonePermissionQueryPort zonePermissionQueryPort;

    @Mock
    private AccessLogCommandPort accessLogCommandPort;

    @InjectMocks
    private ValidateAccessService validateAccessService;

    private CredentialContext paidCredential;
    private DeviceContext gymDevice;

    @BeforeEach
    void setUp() {
        paidCredential = CredentialContext.builder()
                .credentialId(CREDENTIAL_ID)
                .uid(UID)
                .active(true)
                .conjuntoId(CONJUNTO_ID)
                .residentId(RESIDENT_ID)
                .residentName("Ana Pérez")
                .residentActive(true)
                .apartmentId(APARTMENT_ID)
                .apartmentTower("A")
                .apartmentNumber("101")
                .portfolioStatusId((short) 1)
                .portfolioStatus(PortfolioStatus.PAGADO)
                .build();

        gymDevice = DeviceContext.builder()
                .deviceId(DEVICE_UUID)
                .conjuntoId(CONJUNTO_ID)
                .externalDeviceId(DEVICE_ID)
                .deviceName("Chapa Gimnasio")
                .active(true)
                .zoneId(ZONE_ID)
                .zoneName("Gimnasio")
                .build();
    }

    @Test
    @DisplayName("Autoriza cuando cartera es PAGADO y zona está permitida")
    void shouldAuthorizeWhenPaidAndZoneAllowed() {
        when(credentialQueryPort.findActiveByUid(UID)).thenReturn(Optional.of(paidCredential));
        when(deviceQueryPort.findActiveByDeviceId(DEVICE_ID)).thenReturn(Optional.of(gymDevice));
        when(zonePermissionQueryPort.isZoneAllowed((short) 1, ZONE_ID)).thenReturn(true);

        AccessValidationResult result = validateAccessService.validate(UID, DEVICE_ID);

        assertThat(result.isAuthorized()).isTrue();
        assertThat(result.getReason()).isEqualTo(DenialReason.AUTHORIZED);
        assertThat(result.getApartment()).isEqualTo("A-101");
        assertThat(result.getZoneName()).isEqualTo("Gimnasio");

        ArgumentCaptor<AccessAttempt> captor = ArgumentCaptor.forClass(AccessAttempt.class);
        verify(accessLogCommandPort).save(captor.capture());
        assertThat(captor.getValue().isAuthorized()).isTrue();
        assertThat(captor.getValue().getConjuntoId()).isEqualTo(CONJUNTO_ID);
        assertThat(captor.getValue().getCredentialId()).isEqualTo(CREDENTIAL_ID);
        assertThat(captor.getValue().getDeviceId()).isEqualTo(DEVICE_UUID);
    }

    @Test
    @DisplayName("Deniega cuando no existe estado de cuenta en la cartera")
    void shouldDenyWhenPortfolioStatusMissing() {
        CredentialContext withoutPortfolio = CredentialContext.builder()
                .credentialId(CREDENTIAL_ID)
                .uid(UID)
                .active(true)
                .conjuntoId(CONJUNTO_ID)
                .residentId(RESIDENT_ID)
                .residentName("Carlos Ruiz")
                .residentActive(true)
                .apartmentId(APARTMENT_ID)
                .apartmentTower("A")
                .apartmentNumber("101")
                .portfolioStatusId(null)
                .portfolioStatus(null)
                .build();

        when(credentialQueryPort.findActiveByUid(UID)).thenReturn(Optional.of(withoutPortfolio));
        when(deviceQueryPort.findActiveByDeviceId(DEVICE_ID)).thenReturn(Optional.of(gymDevice));

        AccessValidationResult result = validateAccessService.validate(UID, DEVICE_ID);

        assertThat(result.isAuthorized()).isFalse();
        assertThat(result.getReason()).isEqualTo(DenialReason.PORTFOLIO_NOT_PAID);
        verify(zonePermissionQueryPort, never()).isZoneAllowed(any(), any());
        verify(accessLogCommandPort).save(any(AccessAttempt.class));
    }

    @Test
    @DisplayName("Deniega cuando el estado de cuenta no tiene permiso para la zona")
    void shouldDenyWhenPortfolioStatusNotAllowedForZone() {
        CredentialContext overdue = CredentialContext.builder()
                .credentialId(CREDENTIAL_ID)
                .uid(UID)
                .active(true)
                .conjuntoId(CONJUNTO_ID)
                .residentId(RESIDENT_ID)
                .residentName("Carlos Ruiz")
                .residentActive(true)
                .apartmentId(APARTMENT_ID)
                .apartmentTower("A")
                .apartmentNumber("101")
                .portfolioStatusId((short) 2)
                .portfolioStatus(PortfolioStatus.PENDIENTE)
                .build();

        when(credentialQueryPort.findActiveByUid(UID)).thenReturn(Optional.of(overdue));
        when(deviceQueryPort.findActiveByDeviceId(DEVICE_ID)).thenReturn(Optional.of(gymDevice));
        when(zonePermissionQueryPort.isZoneAllowed((short) 2, ZONE_ID)).thenReturn(false);

        AccessValidationResult result = validateAccessService.validate(UID, DEVICE_ID);

        assertThat(result.isAuthorized()).isFalse();
        assertThat(result.getReason()).isEqualTo(DenialReason.ZONE_NOT_ALLOWED);
        assertThat(result.getPortfolioStatus()).isEqualTo("PENDIENTE");
        verify(zonePermissionQueryPort).isZoneAllowed((short) 2, ZONE_ID);
        verify(accessLogCommandPort).save(any(AccessAttempt.class));
    }

    @Test
    @DisplayName("Deniega cuando la zona no está permitida")
    void shouldDenyWhenZoneNotAllowed() {
        when(credentialQueryPort.findActiveByUid(UID)).thenReturn(Optional.of(paidCredential));
        when(deviceQueryPort.findActiveByDeviceId(DEVICE_ID)).thenReturn(Optional.of(gymDevice));
        when(zonePermissionQueryPort.isZoneAllowed(eq((short) 1), eq(ZONE_ID))).thenReturn(false);

        AccessValidationResult result = validateAccessService.validate(UID, DEVICE_ID);

        assertThat(result.isAuthorized()).isFalse();
        assertThat(result.getReason()).isEqualTo(DenialReason.ZONE_NOT_ALLOWED);
        verify(accessLogCommandPort).save(any(AccessAttempt.class));
    }

    @Test
    @DisplayName("Deniega credencial inexistente y no persiste acceso por NOT NULL del esquema")
    void shouldDenyWhenCredentialNotFoundWithoutPersisting() {
        when(credentialQueryPort.findActiveByUid("UNKNOWN")).thenReturn(Optional.empty());
        when(deviceQueryPort.findActiveByDeviceId(DEVICE_ID)).thenReturn(Optional.of(gymDevice));

        AccessValidationResult result = validateAccessService.validate("UNKNOWN", DEVICE_ID);

        assertThat(result.isAuthorized()).isFalse();
        assertThat(result.getReason()).isEqualTo(DenialReason.CREDENTIAL_NOT_FOUND);
        verify(accessLogCommandPort, never()).save(any(AccessAttempt.class));
    }

    @Test
    @DisplayName("Deniega dispositivo inexistente y no persiste acceso por NOT NULL del esquema")
    void shouldDenyWhenDeviceNotFoundWithoutPersisting() {
        when(credentialQueryPort.findActiveByUid(UID)).thenReturn(Optional.of(paidCredential));
        when(deviceQueryPort.findActiveByDeviceId("UNKNOWN-DEV")).thenReturn(Optional.empty());

        AccessValidationResult result = validateAccessService.validate(UID, "UNKNOWN-DEV");

        assertThat(result.isAuthorized()).isFalse();
        assertThat(result.getReason()).isEqualTo(DenialReason.DEVICE_NOT_FOUND);
        verify(accessLogCommandPort, never()).save(any(AccessAttempt.class));
    }

    @Test
    @DisplayName("Deniega cuando el residente está inactivo")
    void shouldDenyWhenResidentInactive() {
        CredentialContext inactive = CredentialContext.builder()
                .credentialId(CREDENTIAL_ID)
                .uid(UID)
                .active(true)
                .conjuntoId(CONJUNTO_ID)
                .residentId(RESIDENT_ID)
                .residentName("Ana Pérez")
                .residentActive(false)
                .apartmentId(APARTMENT_ID)
                .apartmentTower("A")
                .apartmentNumber("101")
                .portfolioStatusId((short) 1)
                .portfolioStatus(PortfolioStatus.PAGADO)
                .build();

        when(credentialQueryPort.findActiveByUid(UID)).thenReturn(Optional.of(inactive));
        when(deviceQueryPort.findActiveByDeviceId(DEVICE_ID)).thenReturn(Optional.of(gymDevice));

        AccessValidationResult result = validateAccessService.validate(UID, DEVICE_ID);

        assertThat(result.isAuthorized()).isFalse();
        assertThat(result.getReason()).isEqualTo(DenialReason.RESIDENT_INACTIVE);
        verify(zonePermissionQueryPort, never()).isZoneAllowed(any(), any());
        verify(accessLogCommandPort).save(any(AccessAttempt.class));
    }
}
