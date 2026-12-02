package co.uts.shoetrack.repository;
import co.uts.shoetrack.domain.CashClosing;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.*;
public interface CashClosingRepository extends JpaRepository<CashClosing,Long> {
    Optional<CashClosing> findByDate(LocalDate date);
    List<CashClosing> findAllByOrderByDateDesc();
}
