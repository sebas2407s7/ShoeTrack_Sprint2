package co.uts.shoetrack.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="sales")
public class Sale {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@Column(nullable=false,unique=true) public String code;
@Column(nullable=false) public LocalDateTime createdAt;
@Column(nullable=false,precision=12,scale=2) public BigDecimal total;
@Enumerated(EnumType.STRING) public SaleStatus status = SaleStatus.PENDIENTE;
public String paymentMethod;
public String createdBy;
public String paidBy;
public LocalDateTime paidAt;
    public Long getId() { return id; }
    public String getCode() { return code; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public BigDecimal getTotal() { return total; }
    public SaleStatus getStatus() { return status; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getCreatedBy() { return createdBy; }
    public String getPaidBy() { return paidBy; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
