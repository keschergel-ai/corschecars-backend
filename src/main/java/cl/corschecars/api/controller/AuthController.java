package cl.corschecars.api.controller;

import cl.corschecars.api.dto.auth.AuthResponse;
import cl.corschecars.api.dto.auth.LoginRequest;
import cl.corschecars.api.dto.auth.RegisterRequest;
import cl.corschecars.api.dto.auth.UserProfileResponse;
import cl.corschecars.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y emisión de JWT")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar una cuenta y devolver un JWT")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y devolver un JWT")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener el perfil autenticado")
    @SecurityRequirement(name = "bearerAuth")
    public UserProfileResponse me(@AuthenticationPrincipal Jwt jwt) {
        return service.getCurrentProfile(jwt.getSubject());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el token de acceso")
    @SecurityRequirement(name = "bearerAuth")
    public AuthResponse refresh(@AuthenticationPrincipal Jwt jwt) {
        return service.refresh(jwt.getSubject());
    }
}
