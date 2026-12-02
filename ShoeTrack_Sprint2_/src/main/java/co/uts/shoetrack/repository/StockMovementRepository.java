package co.uts.shoetrack.repository;
import co.uts.shoetrack.domain.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StockMovementRepository extends JpaRepository<StockMovement,Long> {
List<StockMovement> findTop100ByOrderByOccurredAtDesc();
List<StockMovement> findByProductIdOrderByOccurredAtDesc(Long productId);
}
