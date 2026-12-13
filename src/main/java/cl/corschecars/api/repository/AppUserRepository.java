package cl.corschecars.api.repository;

import cl.corschecars.api.entity.AppUser;
import cl.corschecars.api.entity.UserRole;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    boolean existsByEmail(String email);

    boolean existsByRole(UserRole role);

    Optional<AppUser> findByEmail(String email);
}
