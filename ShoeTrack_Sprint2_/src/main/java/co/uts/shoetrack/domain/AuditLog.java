package co.uts.shoetrack.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="audit_logs")
public class AuditLog {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
public LocalDateTime occurredAt;
public String actor;
public String action;
@Column(length=1500) public String detail;
@Column(length=64) public String previousHash;
@Column(length=64) public String hash;
    public Long getId() { return id; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public String getActor() { return actor; }
    public String getAction() { return action; }
    public String getDetail() { return detail; }
    public String getPreviousHash() { return previousHash; }
    public String getHash() { return hash; }
}
