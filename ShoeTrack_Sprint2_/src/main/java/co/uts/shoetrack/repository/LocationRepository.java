package co.uts.shoetrack.repository;
import co.uts.shoetrack.domain.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface LocationRepository extends JpaRepository<Location,Long> {
Optional<Location> findByNameIgnoreCase(String name);
}
