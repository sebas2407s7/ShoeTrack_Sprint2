package co.uts.shoetrack.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="locations")
public class Location {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@Column(nullable=false,unique=true) public String name;
@Column(name="location_type") public String type;
public String shelf;
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getShelf() { return shelf; }
}
