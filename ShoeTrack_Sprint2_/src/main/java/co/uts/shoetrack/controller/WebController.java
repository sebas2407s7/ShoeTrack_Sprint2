package co.uts.shoetrack.controller;
import co.uts.shoetrack.domain.*;
import co.uts.shoetrack.repository.*;
import co.uts.shoetrack.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class WebController {
    @Autowired ProductRepository products;
    @Autowired LocationRepository locations;
    @Autowired StockRepository stocks;
    @Autowired StockMovementRepository movements;
    @Autowired SaleRepository sales;
    @Autowired SaleLineRepository lines;
    @Autowired CashClosingRepository cashClosings;
    @Autowired UserAccountRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired OperationsService operations;
    @Autowired PasswordResetService resetService;
    @Autowired AuditService auditing;
    private String go(Runnable action,RedirectAttributes redirect,String destination) {
        try {action.run();redirect.addFlashAttribute("success","Operación realizada correctamente.");}
        catch(IllegalArgumentException | org.springframework.orm.ObjectOptimisticLockingFailureException ex){redirect.addFlashAttribute("error",ex.getMessage());}
        catch(org.springframework.dao.DataIntegrityViolationException ex){redirect.addFlashAttribute("error","Ya existe un registro con esos datos.");}
        return "redirect:"+destination;
    }
    @GetMapping("/") public String root(){return "redirect:/catalogo";}
    @GetMapping("/login") public String login(Authentication auth) {return auth==null || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken ? "login":"redirect:/panel";}
    @GetMapping("/recuperar") public String forgot(){return "forgot";}
    @PostMapping("/recuperar") public String recover(@RequestParam String email,RedirectAttributes r){
        resetService.request(email);
        r.addFlashAttribute("success","Si existe la cuenta, se generó un enlace. En esta versión local, revísalo en data/recuperacion-local.txt.");
        return "redirect:/recuperar";
    }
    @GetMapping("/restablecer") public String reset(@RequestParam String token,Model model){
        model.addAttribute("token",token);model.addAttribute("valid",resetService.valid(token));return "reset";
    }
    @PostMapping("/restablecer") public String resetPost(@RequestParam String token,@RequestParam String password,RedirectAttributes r){
        try {resetService.reset(token,password);r.addFlashAttribute("success","Contraseña actualizada. Ya puedes iniciar sesión.");return "redirect:/login";}
        catch(IllegalArgumentException ex){r.addFlashAttribute("error",ex.getMessage());return "redirect:/restablecer?token="+token;}
    }
    @GetMapping("/catalogo") public String catalog(@RequestParam(required=false) String q,@RequestParam(required=false) String talla,
         @RequestParam(required=false) BigDecimal min,@RequestParam(required=false) BigDecimal max,Model m) {
        List<Map<String,Object>> rows=new ArrayList<>();
        for(Product p:products.findAll()){
            if(p.status==ProductStatus.DESCONTINUADO) continue;
            String query=q==null?"":q.toLowerCase().strip();
            if(!query.isBlank() && !(p.name+" "+p.brand+" "+p.sku+" "+p.category).toLowerCase().contains(query))continue;
            if(min!=null&&p.price.compareTo(min)<0)continue;
            if(max!=null&&p.price.compareTo(max)>0)continue;
            List<Stock> variants=stocks.findByProductId(p.id);
            int available=variants.stream().mapToInt(s->s.quantity).sum();
            if(talla!=null&&!talla.isBlank()&&variants.stream().noneMatch(s->s.size.equalsIgnoreCase(talla)&&s.quantity>0))continue;
            Set<String> sizes=new TreeSet<>();for(Stock s:variants)if(s.quantity>0)sizes.add(s.size);
            Map<String,Object> row=new HashMap<>();row.put("product",p);row.put("stockTotal",available);row.put("sizes",String.join(" · ",sizes));rows.add(row);
        }
        m.addAttribute("rows",rows);m.addAttribute("q",q==null?"":q);m.addAttribute("talla",talla==null?"":talla);
        m.addAttribute("min",min);m.addAttribute("max",max);return "catalog";
    }
    @GetMapping("/catalogo/{id}") public String detail(@PathVariable Long id,Model m) {
        Product p=products.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        if(p.status==ProductStatus.DESCONTINUADO) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        m.addAttribute("product",p);m.addAttribute("variants",stocks.findByProductId(id));return "detail";
    }
    @GetMapping("/panel") public String dashboard(Model m,Authentication auth){
        if(auth.getAuthorities().stream().anyMatch(a->"ROLE_CLIENTE".equals(a.getAuthority()))) return "redirect:/catalogo";
        m.addAttribute("username",auth.getName());m.addAttribute("productCount",products.count());m.addAttribute("totalUnits",stocks.findAll().stream().mapToInt(s->s.quantity).sum());
        m.addAttribute("saleCount",sales.count());m.addAttribute("pendingCount",sales.findAll().stream().filter(s->s.status==SaleStatus.PENDIENTE).count());
        m.addAttribute("recentSales",sales.findAllByOrderByCreatedAtDesc().stream().limit(8).toList());return "dashboard";
    }
    @GetMapping("/productos") @PreAuthorize("hasAnyRole('GERENTE','BODEGA','ADMIN')")
    public String productPage(Model m){m.addAttribute("products",products.findAll());return "products";}
    @PostMapping("/productos") @PreAuthorize("hasRole('GERENTE')")
    public String createProduct(@RequestParam String sku,@RequestParam String name,@RequestParam String brand,
       @RequestParam(required=false,defaultValue="") String category,@RequestParam(required=false,defaultValue="") String material,
       @RequestParam(required=false,defaultValue="") String description,@RequestParam BigDecimal price,
       @RequestParam(required=false,defaultValue="") String imageUrl,RedirectAttributes r){
        return go(()->operations.createProduct(sku,name,brand,category,material,description,price,imageUrl),r,"/productos");
    }
    @PostMapping("/productos/{id}/estado") @PreAuthorize("hasRole('GERENTE')")
    public String changeProduct(@PathVariable Long id,@RequestParam ProductStatus status,RedirectAttributes r){return go(()->operations.changeStatus(id,status),r,"/productos");}
    @GetMapping("/ubicaciones") @PreAuthorize("hasAnyRole('BODEGA','GERENTE','ADMIN')")
    public String locationPage(Model m){m.addAttribute("locations",locations.findAll());return "locations";}
    @PostMapping("/ubicaciones") @PreAuthorize("hasRole('BODEGA')")
    public String addLocation(@RequestParam String name,@RequestParam String type,@RequestParam(defaultValue="") String shelf,RedirectAttributes r){return go(()->operations.createLocation(name,type,shelf),r,"/ubicaciones");}
    @GetMapping("/inventario") @PreAuthorize("hasAnyRole('BODEGA','GERENTE','ADMIN')")
    public String stockPage(Model m){m.addAttribute("products",products.findAll());m.addAttribute("locations",locations.findAll());m.addAttribute("stocks",stocks.findAll());return "stock";}
    @PostMapping("/inventario/recibir") @PreAuthorize("hasRole('BODEGA')")
    public String receive(@RequestParam Long productId,@RequestParam Long locationId,@RequestParam String size,@RequestParam String color,@RequestParam int quantity,RedirectAttributes r){
        return go(()->operations.receive(productId,locationId,size,color,quantity),r,"/inventario");
    }
    @PostMapping("/inventario/transferir") @PreAuthorize("hasRole('BODEGA')")
    public String transfer(@RequestParam Long productId,@RequestParam Long originId,@RequestParam Long destinationId,@RequestParam String size,@RequestParam String color,@RequestParam int quantity,RedirectAttributes r){
        return go(()->operations.transfer(productId,originId,destinationId,size,color,quantity),r,"/inventario");
    }
    @GetMapping("/movimientos") @PreAuthorize("hasAnyRole('BODEGA','GERENTE','AUDITOR','ADMIN')")
    public String movements(@RequestParam(required=false) Long productId,
       @RequestParam(required=false) String size,@RequestParam(required=false) String color,
       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,
       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta,Model m){
        List<StockMovement> base = productId==null
            ? movements.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC,"occurredAt"))
            : movements.findByProductIdOrderByOccurredAtDesc(productId);
        List<StockMovement> filtered = base.stream()
            .filter(x->size==null||size.isBlank()||x.size.equalsIgnoreCase(size.strip()))
            .filter(x->color==null||color.isBlank()||x.color.equalsIgnoreCase(color.strip()))
            .filter(x->desde==null || (x.occurredAt!=null && !x.occurredAt.toLocalDate().isBefore(desde)))
            .filter(x->hasta==null || (x.occurredAt!=null && !x.occurredAt.toLocalDate().isAfter(hasta)))
            .limit(200).toList();
        m.addAttribute("products",products.findAll());m.addAttribute("productId",productId);
        m.addAttribute("size",size==null?"":size);m.addAttribute("color",color==null?"":color);
        m.addAttribute("desde",desde);m.addAttribute("hasta",hasta);m.addAttribute("moves",filtered);
        return "movements";
    }
    @GetMapping("/ventas") @PreAuthorize("hasAnyRole('VENDEDOR','CAJERO','GERENTE','ADMIN')")
    public String sales(Model m){m.addAttribute("products",products.findAll());m.addAttribute("locations",locations.findAll());m.addAttribute("sales",sales.findAllByOrderByCreatedAtDesc());return "sales";}
    @PostMapping("/ventas") @PreAuthorize("hasAnyRole('VENDEDOR','CAJERO')")
    public String createSale(@RequestParam Long productId,@RequestParam Long locationId,@RequestParam String size,@RequestParam String color,@RequestParam int quantity,RedirectAttributes r){
        return go(()->operations.createSale(productId,locationId,size,color,quantity),r,"/ventas");
    }
    @PostMapping("/ventas/{id}/cobrar") @PreAuthorize("hasRole('CAJERO')")
    public String pay(@PathVariable Long id,@RequestParam String method,RedirectAttributes r){return go(()->operations.pay(id,method),r,"/ventas");}
    @GetMapping("/ventas/{id}/comprobante") @PreAuthorize("hasAnyRole('VENDEDOR','CAJERO','GERENTE','ADMIN')")
    public String receipt(@PathVariable Long id,Model m){
        Sale sale=sales.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        m.addAttribute("sale",sale);m.addAttribute("lines",lines.findBySaleId(id));return "receipt";
    }
    @GetMapping("/caja") @PreAuthorize("hasAnyRole('CAJERO','GERENTE','ADMIN')")
    public String cashPage(Model m){m.addAttribute("closings",cashClosings.findAllByOrderByDateDesc());
        m.addAttribute("closedToday",cashClosings.findByDate(LocalDate.now()).isPresent());return "cash";}
    @PostMapping("/caja/cerrar") @PreAuthorize("hasRole('CAJERO')")
    public String closeCash(@RequestParam BigDecimal countedCash,RedirectAttributes r){return go(()->operations.closeCash(countedCash),r,"/caja");}
    @GetMapping("/usuarios") @PreAuthorize("hasRole('ADMIN')")
    public String usersPage(Model m){m.addAttribute("users",users.findAll());m.addAttribute("roles",Role.values());return "users";}
    @PostMapping("/usuarios") @PreAuthorize("hasRole('ADMIN')")
    public String addUser(@RequestParam String name,@RequestParam String email,@RequestParam String password,@RequestParam Role role,RedirectAttributes r){
        return go(()->{
            if(name.isBlank()||!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))throw new IllegalArgumentException("Nombre y correo válido obligatorios");
            PasswordPolicy.validate(password);
            if(users.findByEmailIgnoreCase(email.strip()).isPresent())throw new IllegalArgumentException("El correo ya está registrado");
            UserAccount u=new UserAccount();u.fullName=name.strip();u.email=email.strip().toLowerCase();u.passwordHash=encoder.encode(password);u.role=role;users.save(u);
            auditing.record("USUARIO_CREADO","Usuario #"+u.id+" rol "+role);
        },r,"/usuarios");
    }
    @PostMapping("/usuarios/{id}/rol") @PreAuthorize("hasRole('ADMIN')")
    public String updateRole(@PathVariable Long id,@RequestParam Role role,RedirectAttributes r){
        return go(()->{
            UserAccount u=users.findById(id).orElseThrow(()->new IllegalArgumentException("Usuario inexistente"));
            if(u.role==Role.ADMIN && role!=Role.ADMIN && users.findAll().stream().filter(x->x.active&&x.role==Role.ADMIN).count()<=1)
                throw new IllegalArgumentException("No se puede quitar el último administrador activo");
            u.role=role;users.save(u);auditing.record("USUARIO_ROL","Usuario #"+u.id+" rol "+role);
        },r,"/usuarios");
    }
    @PostMapping("/usuarios/{id}/alternar") @PreAuthorize("hasRole('ADMIN')")
    public String toggleUser(@PathVariable Long id,Authentication auth,RedirectAttributes r){
        return go(()->{
            UserAccount u=users.findById(id).orElseThrow(()->new IllegalArgumentException("Usuario inexistente"));
            if(u.email.equalsIgnoreCase(auth.getName()))throw new IllegalArgumentException("No puedes desactivar tu propia cuenta");
            if(u.active && u.role==Role.ADMIN && users.findAll().stream().filter(x->x.active&&x.role==Role.ADMIN).count()<=1)
                throw new IllegalArgumentException("No se puede desactivar el último administrador");
            u.active=!u.active;users.save(u);auditing.record("USUARIO_ESTADO","Usuario #"+u.id+" activo "+u.active);
        },r,"/usuarios");
    }
}
