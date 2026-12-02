package co.uts.shoetrack.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name="products")
public class Product {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@Column(nullable=false,unique=true) public String sku;
@Column(nullable=false) public String name;
@Column(nullable=false) public String brand;
public String material;
public String category;
@Column(length=1000) public String description;
@Column(nullable=false,precision=12,scale=2) public BigDecimal price;
public String imageUrl;
@Enumerated(EnumType.STRING) public ProductStatus status = ProductStatus.ACTIVO;
    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public String getMaterial() { return material; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public ProductStatus getStatus() { return status; }
}
