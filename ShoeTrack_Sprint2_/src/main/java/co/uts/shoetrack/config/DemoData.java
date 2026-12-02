package co.uts.shoetrack.config;
import co.uts.shoetrack.domain.*;
import co.uts.shoetrack.repository.*;
import co.uts.shoetrack.service.AuditService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class DemoData {
    @Autowired UserAccountRepository users;
    @Autowired ProductRepository products;
    @Autowired LocationRepository locations;
    @Autowired StockRepository stocks;
    @Autowired StockMovementRepository movements;
    @Autowired AuditService audit;
    @Autowired PasswordEncoder encoder;
    @Bean CommandLineRunner seedDemo() {
        return args->{
            if(users.count()==0){
                String[] names={"Administrador","Gerencia","Vendedor","Cajero","Bodega","Envíos","Servicio","Calidad","Auditor","Cliente"};
                Role[] roles=Role.values();
                for(int i=0;i<roles.length;i++){
                    UserAccount u=new UserAccount();u.fullName=names[i]+" Demo";u.email=roles[i].name().toLowerCase()+"@shoetrack.local";
                    u.passwordHash=encoder.encode("Demo1234!");u.role=roles[i];u.active=true;users.save(u);
                }
            }
            if(locations.count()==0){
                for(String name:new String[]{"Bodega Central","Tienda Centro","Tienda Norte"}){
                    Location l=new Location();l.name=name;l.type=name.startsWith("Bodega")?"BODEGA":"TIENDA";l.shelf="Zona principal";locations.save(l);
                }
            }
            if(products.count()==0){
                String[][] items={{"ST-001","Velocity Runner","UrbanStep","Deportivo","Malla transpirable","Zapatilla ligera para entrenamiento","189900"},
                    {"ST-002","Classic Court","Northline","Casual","Cuero sintético","Silueta clásica unisex","159900"},
                    {"ST-003","Trail Explorer","Summit","Outdoor","Textil reforzado","Suela antideslizante para senderismo","249900"},
                    {"ST-004","Street Motion","UrbanStep","Urbano","Textil y caucho","Confort urbano de uso diario","174900"}};
                for(String[] a:items){
                    Product p=new Product();p.sku=a[0];p.name=a[1];p.brand=a[2];p.category=a[3];p.material=a[4];p.description=a[5];p.price=new BigDecimal(a[6]);p.imageUrl="";products.save(p);
                    for(Location l:locations.findAll())for(String size:new String[]{"37","38","39","40","41"}){
                        Stock s=new Stock();s.product=p;s.location=l;s.size=size;s.color=p.id%2==0?"Blanco":"Negro";s.quantity=3+(int)(p.id%4);stocks.save(s);
                        StockMovement m=new StockMovement();m.product=p;m.destination=l;m.size=size;m.color=s.color;
                        m.quantity=s.quantity;m.type="INVENTARIO_INICIAL";m.actor="SISTEMA";
                        m.occurredAt=LocalDateTime.now(java.time.ZoneOffset.UTC);movements.save(m);
                    }
                }
                audit.record("INVENTARIO_INICIAL","Carga de modelos, tallas y ubicaciones ficticias");
            }
        };
    }
}
