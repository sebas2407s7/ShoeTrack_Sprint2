package co.uts.shoetrack.service;
import co.uts.shoetrack.domain.*;
import co.uts.shoetrack.repository.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class OperationsService {
    @Autowired ProductRepository products;
    @Autowired LocationRepository locations;
    @Autowired StockRepository stocks;
    @Autowired StockMovementRepository movements;
    @Autowired SaleRepository sales;
    @Autowired SaleLineRepository lines;
    @Autowired AuditService audit;
    @Autowired CashClosingRepository cashClosings;
    private static void require(boolean condition,String message) { if(!condition) throw new IllegalArgumentException(message); }
    private Product product(Long id) { return products.findById(id).orElseThrow(()->new IllegalArgumentException("Calzado no encontrado")); }
    private Location location(Long id) { return locations.findById(id).orElseThrow(()->new IllegalArgumentException("Ubicación no encontrada")); }
    private Sale sale(Long id) { return sales.findById(id).orElseThrow(()->new IllegalArgumentException("Venta no encontrada")); }
    private String clean(String s) { return s==null?"":s.strip(); }
    private Stock stock(Product p,Location l,String size,String color) {
        return stocks.findByProductIdAndLocationIdAndSizeIgnoreCaseAndColorIgnoreCase(p.id,l.id,size,color).orElseGet(()->{
            Stock s=new Stock();s.product=p;s.location=l;s.size=size;s.color=color;s.quantity=0;return stocks.saveAndFlush(s);
        });
    }
    private void movement(Product p,Location from,Location to,String size,String color,int quantity,String type) {
        StockMovement m=new StockMovement();m.product=p;m.origin=from;m.destination=to;m.size=size;m.color=color;
        m.quantity=quantity;m.type=type;m.actor=audit.actor();m.occurredAt=LocalDateTime.now(java.time.ZoneOffset.UTC);movements.save(m);
    }
    @Transactional
    public Product createProduct(String sku,String name,String brand,String category,String material,String description,BigDecimal price,String imageUrl) {
        require(!clean(sku).isEmpty() && !clean(name).isEmpty() && !clean(brand).isEmpty(),"SKU, nombre y marca son obligatorios");
        require(price!=null && price.signum()>0,"El precio debe ser mayor que cero");
        require(products.findBySkuIgnoreCase(clean(sku)).isEmpty(),"Este SKU ya está registrado");
        Product p=new Product();p.sku=clean(sku).toUpperCase();p.name=clean(name);p.brand=clean(brand);
        p.category=clean(category);p.material=clean(material);p.description=clean(description);p.price=price;p.imageUrl=clean(imageUrl);
        products.save(p);audit.record("PRODUCTO_CREADO","SKU "+p.sku);return p;
    }
    @Transactional
    public void changeStatus(Long productId,ProductStatus newStatus) {
        Product p=product(productId);
        require(p.status!=ProductStatus.DESCONTINUADO,"Un calzado descontinuado no se puede modificar");
        p.status=newStatus;products.save(p);audit.record("ESTADO_PRODUCTO","SKU "+p.sku+" -> "+newStatus);
    }
    @Transactional
    public void createLocation(String name,String type,String shelf) {
        require(!clean(name).isBlank(),"Indica el nombre de la ubicación");
        require(java.util.Set.of("BODEGA","TIENDA").contains(type),"Tipo inválido");
        require(locations.findByNameIgnoreCase(clean(name)).isEmpty(),"La ubicación ya existe");
        Location l=new Location();l.name=clean(name);l.type=type;l.shelf=clean(shelf);
        locations.save(l);audit.record("UBICACION_CREADA","Ubicación #"+l.id);
    }
    @Transactional
    public void receive(Long productId,Long locationId,String size,String color,int quantity) {
        require(quantity>0,"Cantidad inválida");require(!clean(size).isBlank()&&!clean(color).isBlank(),"Talla y color obligatorios");
        Product p=product(productId);require(p.status!=ProductStatus.DESCONTINUADO,"Producto descontinuado");
        Location l=location(locationId);Stock s=stock(p,l,clean(size),clean(color));
        require(s.quantity<=Integer.MAX_VALUE-quantity,"La cantidad supera la capacidad del inventario");
        s.quantity+=quantity;stocks.save(s);
        movement(p,null,l,s.size,s.color,quantity,"RECEPCION");audit.record("RECEPCION","SKU "+p.sku+" cantidad "+quantity+" destino "+l.id);
    }
    @Transactional
    public void transfer(Long productId,Long originId,Long destinationId,String size,String color,int quantity) {
        require(quantity>0,"Cantidad inválida");require(originId!=null && destinationId!=null && !originId.equals(destinationId),"El origen y destino deben ser distintos");
        require(!clean(size).isBlank() && !clean(color).isBlank(),"Talla y color obligatorios");
        Product p=product(productId);require(p.status!=ProductStatus.DESCONTINUADO,"Producto descontinuado");
        Location from=location(originId),to=location(destinationId);
        Stock original=stocks.findByProductIdAndLocationIdAndSizeIgnoreCaseAndColorIgnoreCase(p.id,from.id,clean(size),clean(color))
             .orElseThrow(()->new IllegalArgumentException("No existe stock en origen"));
        require(original.quantity>=quantity,"Stock insuficiente para transferir");
        Stock target=stock(p,to,clean(size),clean(color));
        require(target.quantity<=Integer.MAX_VALUE-quantity,"La cantidad supera la capacidad del inventario destino");
        original.quantity-=quantity;target.quantity+=quantity;
        stocks.save(original);stocks.save(target);movement(p,from,to,original.size,original.color,quantity,"TRANSFERENCIA");
        audit.record("TRANSFERENCIA","SKU "+p.sku+" unidades "+quantity+" "+originId+" -> "+destinationId);
    }
    @Transactional
    public Sale createSale(Long productId,Long locationId,String size,String color,int quantity) {
        require(quantity>0,"La cantidad debe ser positiva");
        require(!clean(size).isBlank() && !clean(color).isBlank(),"Talla y color obligatorios");
        Product p=product(productId);require(p.status==ProductStatus.ACTIVO,"Este calzado no está disponible para venta");
        Location l=location(locationId);
        Stock stock=stocks.findByProductIdAndLocationIdAndSizeIgnoreCaseAndColorIgnoreCase(p.id,l.id,clean(size),clean(color))
             .orElseThrow(()->new IllegalArgumentException("No hay inventario de esa talla y color"));
        require(stock.quantity>=quantity,"Stock insuficiente");
        Sale sale=new Sale();sale.code="ST-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();sale.createdAt=LocalDateTime.now();
        sale.createdBy=audit.actor();sale.total=p.price.multiply(BigDecimal.valueOf(quantity));sale.status=SaleStatus.PENDIENTE;sales.save(sale);
        SaleLine line=new SaleLine();line.sale=sale;line.product=p;line.location=l;line.size=stock.size;line.color=stock.color;line.quantity=quantity;line.unitPrice=p.price;lines.save(line);
        audit.record("VENTA_CREADA",sale.code+" pendiente de cobro");return sale;
    }
    @Transactional
    public void pay(Long saleId,String paymentMethod) {
        Sale sale=sale(saleId);require(sale.status==SaleStatus.PENDIENTE,"Esta venta ya fue procesada");
        require(cashClosings.findByDate(LocalDate.now()).isEmpty(),"La caja de hoy está cerrada; no se pueden registrar nuevos cobros");
        require(java.util.Set.of("EFECTIVO","TARJETA","TRANSFERENCIA").contains(paymentMethod),"Medio de pago no permitido");
        for(SaleLine line:lines.findBySaleId(sale.id)) {
            require(line.product.status==ProductStatus.ACTIVO,"Un producto de la venta ya no está activo");
            Stock s=stocks.findByProductIdAndLocationIdAndSizeIgnoreCaseAndColorIgnoreCase(line.product.id,line.location.id,line.size,line.color)
                 .orElseThrow(()->new IllegalArgumentException("Sin inventario para el cobro"));
            require(s.quantity>=line.quantity,"Stock insuficiente: "+line.product.name+" / "+line.size);
            s.quantity-=line.quantity;stocks.save(s);movement(line.product,line.location,null,line.size,line.color,line.quantity,"VENTA");
        }
        sale.status=SaleStatus.PAGADA;sale.paymentMethod=paymentMethod;sale.paidBy=audit.actor();sale.paidAt=LocalDateTime.now();sales.save(sale);
        audit.record("VENTA_PAGADA",sale.code+" total $"+sale.total);
    }
    @Transactional
    public CashClosing closeCash(BigDecimal countedCash) {
        require(countedCash!=null && countedCash.signum()>=0,"El efectivo contado debe ser cero o mayor");
        LocalDate date=LocalDate.now();
        require(cashClosings.findByDate(date).isEmpty(),"La caja de hoy ya está cerrada");
        CashClosing closing=new CashClosing();closing.date=date;closing.closedAt=LocalDateTime.now(ZoneOffset.UTC);
        closing.countedCash=countedCash;closing.actor=audit.actor();
        for(Sale s:sales.findAll()){
            if(s.paidAt==null || !s.paidAt.toLocalDate().equals(date))continue;
            if("EFECTIVO".equals(s.paymentMethod))closing.cash=closing.cash.add(s.total);
            else if("TARJETA".equals(s.paymentMethod))closing.card=closing.card.add(s.total);
            else if("TRANSFERENCIA".equals(s.paymentMethod))closing.transfer=closing.transfer.add(s.total);
        }
        closing.total=closing.cash.add(closing.card).add(closing.transfer);
        closing.difference=closing.countedCash.subtract(closing.cash);
        cashClosings.save(closing);
        audit.record("CIERRE_CAJA","Día "+date+" total "+closing.total+" diferencia "+closing.difference);
        return closing;
    }
}
