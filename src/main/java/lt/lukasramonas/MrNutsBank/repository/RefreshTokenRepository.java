package lt.lukasramonas.MrNutsBank.repository;

import lt.lukasramonas.MrNutsBank.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    void deleteByUserId(Long id);
    Optional<RefreshToken> findByToken(String token);
}