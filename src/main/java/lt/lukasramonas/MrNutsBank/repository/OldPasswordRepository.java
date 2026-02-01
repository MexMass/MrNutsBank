package lt.lukasramonas.MrNutsBank.repository;

import lt.lukasramonas.MrNutsBank.model.OldPassword;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OldPasswordRepository extends JpaRepository<OldPassword, Long> {
    List<OldPassword> findAllByUserId(Long id);
}
