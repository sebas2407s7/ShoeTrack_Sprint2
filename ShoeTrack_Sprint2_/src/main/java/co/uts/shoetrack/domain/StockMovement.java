package co.uts.shoetrack.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="stock_movements")
public class StockMovement {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@ManyToOne(optional=false) public Product product;
@ManyToOne public Location origin;
@ManyToOne public Location destination;
public String size;
public String color;
public int quantity;
@Column(name="movement_type") public String type;
public String actor;
public LocalDateTime occurredAt;
    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public Location getOrigin() { return origin; }
    public Location getDestination() { return destination; }
    public String getSize() { return size; }
    public String getColor() { return color; }
    public int getQuantity() { return quantity; }
    public String getType() { return type; }
    public String getActor() { return actor; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
}
