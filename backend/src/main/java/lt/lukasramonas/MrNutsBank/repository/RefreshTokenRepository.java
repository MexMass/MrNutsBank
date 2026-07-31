package lt.lukasramonas.MrNutsBank.repository;

import lt.lukasramonas.MrNutsBank.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser_id(Long id);
    @Modifying
    @Query(value = "DELETE FROM refresh_token WHERE user_id = (SELECT id FROM users WHERE email = ?1)", nativeQuery = true)
    void deleteByEmail(String email);
}