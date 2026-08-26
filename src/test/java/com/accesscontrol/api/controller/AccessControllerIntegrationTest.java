package com.accesscontrol.api.controller;

import com.accesscontrol.api.infrastructure.persistence.entity.AccesoEntity;
import com.accesscontrol.api.infrastructure.persistence.repository.AccesoJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class AccessControllerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("conjunto")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.baseline-on-migrate", () -> "false");
        registry.add("spring.flyway.baseline-version", () -> "0");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccesoJpaRepository accesoJpaRepository;

    @Test
    @DisplayName("POST /api/v1/access/validate autoriza acceso válido")
    void shouldAuthorizeValidAccess() throws Exception {
        accesoJpaRepository.deleteAll();

        performValidate("04A1B2C3D4E5F6", "GYM-001")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorized", is(true)))
                .andExpect(jsonPath("$.residentName", is("Ana Pérez")))
                .andExpect(jsonPath("$.apartment", is("A-101")))
                .andExpect(jsonPath("$.zoneName", is("Gimnasio")))
                .andExpect(jsonPath("$.portfolioStatus", is("PAGADO")));

        List<AccesoEntity> logs = accesoJpaRepository.findAll();
        assertThat(logs).hasSize(1);
        assertThat(logs.getFirst().getAutorizado()).isTrue();
        assertThat(logs.getFirst().getConjuntoId()).isNotNull();
    }

    @Test
    @DisplayName("POST /api/v1/access/validate deniega credencial inexistente sin insertar acceso")
    void shouldDenyUnknownCredentialWithoutAccessRow() throws Exception {
        accesoJpaRepository.deleteAll();

        performValidate("NFC-UNKNOWN", "GYM-001")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorized", is(false)));

        assertThat(accesoJpaRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("POST /api/v1/access/validate deniega dispositivo inexistente sin insertar acceso")
    void shouldDenyUnknownDeviceWithoutAccessRow() throws Exception {
        accesoJpaRepository.deleteAll();

        performValidate("04A1B2C3D4E5F6", "UNKNOWN-DEV")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorized", is(false)));

        assertThat(accesoJpaRepository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("POST /api/v1/access/validate retorna 400 si faltan campos")
    void shouldReturnBadRequestWhenPayloadInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/access/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "uid": "" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.details", notNullValue()));
    }

    private ResultActions performValidate(String uid, String deviceId) throws Exception {
        return mockMvc.perform(post("/api/v1/access/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "uid": "%s",
                          "deviceId": "%s"
                        }
                        """.formatted(uid, deviceId)));
    }
}
