package co.uts.shoetrack.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
@Table(name="cash_closings")
public class CashClosing {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(name="closing_day",nullable=false,unique=true) public LocalDate date;
    @Column(nullable=false,precision=13,scale=2) public BigDecimal cash = BigDecimal.ZERO;
    @Column(nullable=false,precision=13,scale=2) public BigDecimal card = BigDecimal.ZERO;
    @Column(nullable=false,precision=13,scale=2) public BigDecimal transfer = BigDecimal.ZERO;
    @Column(nullable=false,precision=13,scale=2) public BigDecimal total = BigDecimal.ZERO;
    @Column(nullable=false,precision=13,scale=2) public BigDecimal countedCash = BigDecimal.ZERO;
    @Column(nullable=false,precision=13,scale=2) public BigDecimal difference = BigDecimal.ZERO;
    public String actor;
    public LocalDateTime closedAt;
    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public BigDecimal getCash() { return cash; }
    public BigDecimal getCard() { return card; }
    public BigDecimal getTransfer() { return transfer; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getCountedCash() { return countedCash; }
    public BigDecimal getDifference() { return difference; }
    public String getActor() { return actor; }
    public LocalDateTime getClosedAt() { return closedAt; }
}
