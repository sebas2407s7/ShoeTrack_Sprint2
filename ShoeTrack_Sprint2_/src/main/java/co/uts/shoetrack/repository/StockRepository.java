package co.uts.shoetrack.repository;
import co.uts.shoetrack.domain.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StockRepository extends JpaRepository<Stock,Long> {
Optional<Stock> findByProductIdAndLocationIdAndSizeIgnoreCaseAndColorIgnoreCase(Long productId, Long locationId, String size, String color);
List<Stock> findByProductId(Long productId);
}
