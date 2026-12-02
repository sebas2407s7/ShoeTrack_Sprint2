package co.uts.shoetrack.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="user_accounts")
public class UserAccount {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@Column(nullable=false,unique=true) public String email;
@Column(nullable=false) public String fullName;
@Column(nullable=false) public String passwordHash;
@Enumerated(EnumType.STRING) @Column(name="user_role",nullable=false) public Role role;
public boolean active = true;
public int failedAttempts = 0;
public LocalDateTime firstFailureAt;
public LocalDateTime lockedUntil;
public String resetTokenHash;
public LocalDateTime resetExpiresAt;
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }
    public int getFailedAttempts() { return failedAttempts; }
    public LocalDateTime getFirstFailureAt() { return firstFailureAt; }
    public LocalDateTime getLockedUntil() { return lockedUntil; }
    public String getResetTokenHash() { return resetTokenHash; }
    public LocalDateTime getResetExpiresAt() { return resetExpiresAt; }
}
