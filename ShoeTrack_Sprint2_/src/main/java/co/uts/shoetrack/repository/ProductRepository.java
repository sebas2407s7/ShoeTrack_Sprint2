package co.uts.shoetrack.repository;
import co.uts.shoetrack.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ProductRepository extends JpaRepository<Product,Long> {
Optional<Product> findBySkuIgnoreCase(String sku);
}
