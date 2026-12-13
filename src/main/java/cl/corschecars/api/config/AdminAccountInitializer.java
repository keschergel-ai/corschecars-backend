package cl.corschecars.api.config;

import cl.corschecars.api.entity.AppUser;
import cl.corschecars.api.entity.UserRole;
import cl.corschecars.api.repository.AppUserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class AdminAccountInitializer implements ApplicationRunner {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminAccountInitializer.class);
    private static final int MIN_PASSWORD_LENGTH = 12;
    private static final int MAX_BCRYPT_PASSWORD_BYTES = 72;

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminAccountInitializer(
            AppUserRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin.email:admin@corschecars.cl}") String email,
            @Value("${app.bootstrap.admin.password:}") String password) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (repository.existsByRole(UserRole.ADMIN)) {
            return;
        }

        if (password.isBlank()) {
            LOGGER.warn("No se creó el administrador inicial: configura APP_BOOTSTRAP_ADMIN_PASSWORD.");
            return;
        }

        if (repository.existsByEmail(email)) {
            throw new IllegalStateException(
                    "El correo configurado para el administrador inicial ya pertenece a otra cuenta.");
        }

        int passwordBytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (password.length() < MIN_PASSWORD_LENGTH || passwordBytes > MAX_BCRYPT_PASSWORD_BYTES) {
            throw new IllegalStateException(
                    "Configura APP_BOOTSTRAP_ADMIN_PASSWORD con al menos 12 caracteres y no más de 72 bytes UTF-8.");
        }

        repository.save(new AppUser(
                email,
                passwordEncoder.encode(password),
                UserRole.ADMIN));
    }
}
