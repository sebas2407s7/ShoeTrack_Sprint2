package co.uts.shoetrack.repository;
import co.uts.shoetrack.domain.SaleLine;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SaleLineRepository extends JpaRepository<SaleLine,Long> {
List<SaleLine> findBySaleId(Long saleId);
}
