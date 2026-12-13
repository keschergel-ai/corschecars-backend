package cl.corschecars.api.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.corschecars.api.config.WebConfig;
import cl.corschecars.api.dto.auth.AuthResponse;
import cl.corschecars.api.dto.auth.UserProfileResponse;
import cl.corschecars.api.security.SecurityConfig;
import cl.corschecars.api.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc
@Import({SecurityConfig.class, WebConfig.class})
@TestPropertySource(properties = "app.cors.allowed-origin=http://localhost:5173")
class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void profileEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void profileReturnsTheAuthenticatedUsersPersistedRole() throws Exception {
        when(authService.getCurrentProfile("client@example.com"))
                .thenReturn(new UserProfileResponse("client@example.com", "USER"));

        mockMvc.perform(get("/api/auth/me")
                        .with(jwt().jwt(token -> token.subject("client@example.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("client@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(authService).getCurrentProfile("client@example.com");
    }

    @Test
    void refreshIssuesANewAccessTokenForTheAuthenticatedUser() throws Exception {
        when(authService.refresh("client@example.com"))
                .thenReturn(new AuthResponse("new-token", "Bearer", 3600, "client@example.com", "USER"));

        mockMvc.perform(post("/api/auth/refresh")
                        .with(jwt().jwt(token -> token.subject("client@example.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-token"))
                .andExpect(jsonPath("$.email").value("client@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(authService).refresh("client@example.com");
    }
}
