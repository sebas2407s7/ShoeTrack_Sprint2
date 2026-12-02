package co.uts.shoetrack.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="stock_items", uniqueConstraints=@UniqueConstraint(name="uq_stock_variant",columnNames={"product_id","location_id","size","color"}))
public class Stock {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@ManyToOne(optional=false) public Product product;
@ManyToOne(optional=false) public Location location;
@Column(nullable=false) public String size;
@Column(nullable=false) public String color;
public int quantity;
@Version public long version;
    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public Location getLocation() { return location; }
    public String getSize() { return size; }
    public String getColor() { return color; }
    public int getQuantity() { return quantity; }
    public long getVersion() { return version; }
}
