package co.uts.shoetrack.repository;
import co.uts.shoetrack.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserAccountRepository extends JpaRepository<UserAccount,Long> {
Optional<UserAccount> findByEmailIgnoreCase(String email);
}
