package cl.corschecars.api.config;

import cl.corschecars.api.entity.AppUser;
import cl.corschecars.api.entity.UserRole;
import cl.corschecars.api.repository.AppUserRepository;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AdminAccountInitializerTest {
    private static final String INITIAL_PASSWORD = "Strong-Admin-Pass-2026";

    @Mock
    private AppUserRepository repository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    @Test
    void createsDefaultAdminWithBcryptEncodedPasswordWhenNoAdminExists() throws Exception {
        when(repository.existsByRole(UserRole.ADMIN)).thenReturn(false);
        when(repository.existsByEmail("admin@corschecars.cl")).thenReturn(false);
        AdminAccountInitializer initializer = new AdminAccountInitializer(
                repository, passwordEncoder, "admin@corschecars.cl", INITIAL_PASSWORD);

        initializer.run(new DefaultApplicationArguments(new String[0]));

        ArgumentCaptor<AppUser> userCaptor = ArgumentCaptor.forClass(AppUser.class);
        verify(repository).save(userCaptor.capture());
        AppUser savedUser = userCaptor.getValue();
        assertEquals("admin@corschecars.cl", savedUser.getEmail());
        assertEquals(UserRole.ADMIN, savedUser.getRole());
        assertTrue(passwordEncoder.matches(INITIAL_PASSWORD, savedUser.getPasswordHash()));
        assertTrue(savedUser.getPasswordHash().startsWith("$2"));
    }

    @Test
    void doesNotChangeExistingAdminAccounts() throws Exception {
        when(repository.existsByRole(UserRole.ADMIN)).thenReturn(true);
        AdminAccountInitializer initializer = new AdminAccountInitializer(
                repository, passwordEncoder, "admin@corschecars.cl", INITIAL_PASSWORD);

        initializer.run(new DefaultApplicationArguments(new String[0]));

        verify(repository, never()).save(any());
    }

    @Test
    void skipsAdminCreationWithoutConfiguredPassword() throws Exception {
        when(repository.existsByRole(UserRole.ADMIN)).thenReturn(false);
        AdminAccountInitializer initializer = new AdminAccountInitializer(
                repository, passwordEncoder, "admin@corschecars.cl", "");

        initializer.run(new DefaultApplicationArguments(new String[0]));

        verify(repository, never()).existsByEmail("admin@corschecars.cl");
        verify(repository, never()).save(any());
    }
}
