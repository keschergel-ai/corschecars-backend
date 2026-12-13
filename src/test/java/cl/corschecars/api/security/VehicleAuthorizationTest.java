package cl.corschecars.api.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.corschecars.api.controller.VehicleController;
import cl.corschecars.api.dto.vehicle.VehicleResponse;
import cl.corschecars.api.service.VehicleService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VehicleController.class)
@AutoConfigureMockMvc
@Import({SecurityConfig.class, cl.corschecars.api.config.WebConfig.class})
@TestPropertySource(properties = "app.cors.allowed-origin=http://localhost:5173")
class VehicleAuthorizationTest {
    private static final String VEHICLE_JSON = """
            {
              "nombre": "Toyota Corolla",
              "precio": 15990000,
              "categoria": "Seminuevos",
              "imagen": "https://example.com/vehicle.jpg",
              "descripcion": "Sedán seminuevo."
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VehicleService vehicleService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private VehicleResponse vehicleResponse;

    @BeforeEach
    void setUp() {
        vehicleResponse = new VehicleResponse(
                1L,
                "Toyota Corolla",
                new BigDecimal("15990000"),
                "Seminuevos",
                "https://example.com/vehicle.jpg",
                "Sedán seminuevo.");
    }

    @Test
    void userCannotCreateVehicle() throws Exception {
        mockMvc.perform(post("/api/vehiculos")
                        .with(user("client").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VEHICLE_JSON))
                .andExpect(status().isForbidden());

        verifyNoInteractions(vehicleService);
    }

    @Test
    void userCannotUpdateVehicle() throws Exception {
        mockMvc.perform(put("/api/vehiculos/1")
                        .with(user("client").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VEHICLE_JSON))
                .andExpect(status().isForbidden());

        verifyNoInteractions(vehicleService);
    }

    @Test
    void userCannotDeleteVehicle() throws Exception {
        mockMvc.perform(delete("/api/vehiculos/1")
                        .with(user("client").roles("USER")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(vehicleService);
    }

    @Test
    void adminCanCreateVehicle() throws Exception {
        when(vehicleService.create(any())).thenReturn(vehicleResponse);

        mockMvc.perform(post("/api/vehiculos")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VEHICLE_JSON))
                .andExpect(status().isCreated());

        verify(vehicleService).create(any());
    }

    @Test
    void adminCanUpdateVehicle() throws Exception {
        when(vehicleService.update(org.mockito.ArgumentMatchers.eq(1L), any()))
                .thenReturn(vehicleResponse);

        mockMvc.perform(put("/api/vehiculos/1")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VEHICLE_JSON))
                .andExpect(status().isOk());

        verify(vehicleService).update(org.mockito.ArgumentMatchers.eq(1L), any());
    }

    @Test
    void adminCanDeleteVehicle() throws Exception {
        mockMvc.perform(delete("/api/vehiculos/1")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());

        verify(vehicleService).delete(1L);
    }

    @Test
    void vehicleCatalogRemainsPublic() throws Exception {
        when(vehicleService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/vehiculos"))
                .andExpect(status().isOk());

        verify(vehicleService).findAll();
    }
}
