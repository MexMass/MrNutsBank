package lt.lukasramonas.MrNutsBank.repository;

import lt.lukasramonas.MrNutsBank.model.CodeEmail;
import lt.lukasramonas.MrNutsBank.util.Enum.CodeEmailType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CodeEmailRepository extends JpaRepository<CodeEmail, Long> {
    Optional<CodeEmail> findByUserIdAndType(Long id, CodeEmailType emailType);
}