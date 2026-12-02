package co.uts.shoetrack.repository;
import co.uts.shoetrack.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AuditLogRepository extends JpaRepository<AuditLog,Long> {
Optional<AuditLog> findTopByOrderByIdDesc();
List<AuditLog> findTop200ByOrderByIdDesc();
}
