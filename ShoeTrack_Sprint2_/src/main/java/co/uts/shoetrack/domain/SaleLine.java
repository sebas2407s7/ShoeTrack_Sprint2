package co.uts.shoetrack.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="sale_lines")
public class SaleLine {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@ManyToOne(optional=false) public Sale sale;
@ManyToOne(optional=false) public Product product;
@ManyToOne(optional=false) public Location location;
public String size;
public String color;
public int quantity;
@Column(precision=12,scale=2) public BigDecimal unitPrice;
    public Long getId() { return id; }
    public Sale getSale() { return sale; }
    public Product getProduct() { return product; }
    public Location getLocation() { return location; }
    public String getSize() { return size; }
    public String getColor() { return color; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
}
