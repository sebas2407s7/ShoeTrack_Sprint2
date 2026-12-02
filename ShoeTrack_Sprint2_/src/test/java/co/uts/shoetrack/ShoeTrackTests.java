package co.uts.shoetrack;

import co.uts.shoetrack.domain.*;
import co.uts.shoetrack.repository.*;
import co.uts.shoetrack.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ShoeTrackTests {
    @Autowired MockMvc mvc;
    @Autowired ProductRepository products;
    @Autowired StockRepository stocks;
    @Autowired StockMovementRepository movements;
    @Autowired LocationRepository locations;
    @Autowired UserAccountRepository users;
    @Autowired SaleRepository sales;
    @Autowired SaleLineRepository lines;
    @Autowired CashClosingRepository closings;
    @Autowired OperationsService operations;
    @Autowired AuditService audit;
    @Autowired PasswordResetService passwords;

    private Stock variant() {return stocks.findAll().stream().filter(s->s.quantity>0).findFirst().orElseThrow();}
    private Sale pending(){Stock v=variant();return operations.createSale(v.product.id,v.location.id,v.size,v.color,1);}
    private Sale paid(){Sale s=pending();operations.pay(s.id,"EFECTIVO");return sales.findById(s.id).orElseThrow();}

    @Test void hu01SeedHasTenRoles() {
        assertEquals(10,users.count());
        assertEquals(10,users.findAll().stream().map(u->u.role).distinct().count());
    }
    @Test void hu01LoginPageAccessible() throws Exception {mvc.perform(get("/login")).andExpect(status().isOk());}
    @Test void hu02EnforcesPasswordPolicy() {
        assertThrows(IllegalArgumentException.class,()->PasswordPolicy.validate("abcdefgh"));
        assertDoesNotThrow(()->PasswordPolicy.validate("ClaveFuerte123!"));
    }
    @Test void hu02ResetTokenExpiresAfterUse() throws Exception {
        passwords.request("vendedor@shoetrack.local");
        String file=Files.readString(Path.of("data","recuperacion-local.txt"));
        String token=file.substring(file.lastIndexOf("token=")+6).strip().split("\\s+")[0];
        assertTrue(passwords.valid(token));
        passwords.reset(token,"ClaveNueva123!");
        assertFalse(passwords.valid(token));
    }
    @Test @WithMockUser(roles="ADMIN") void hu03AdminCanOpenUsers() throws Exception {
        mvc.perform(get("/usuarios")).andExpect(status().isOk());
    }
    @Test @WithMockUser(roles="ADMIN") void hu03AdminCanChangeRoles() throws Exception {
        UserAccount user=users.findByEmailIgnoreCase("vendedor@shoetrack.local").orElseThrow();
        mvc.perform(post("/usuarios/{id}/rol",user.id).param("role","BODEGA").with(csrf()))
           .andExpect(status().is3xxRedirection());
        assertEquals(Role.BODEGA,users.findById(user.id).orElseThrow().role);
    }
    @Test @WithMockUser(roles="CLIENTE") void hu04ClientCannotAccessInternalUsers() throws Exception {
        mvc.perform(get("/usuarios")).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(roles="BODEGA") void hu04WarehouseCannotRegisterProduct() throws Exception {
        mvc.perform(post("/productos").with(csrf())).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(roles="GERENTE") void hu05ManagerCreatesModel() {
        Product p=operations.createProduct("PR-100","Calzado Prueba","Marca Demo","Deportivo","Textil","Modelo de prueba",new BigDecimal("100000"),"");
        assertEquals("PR-100",products.findById(p.id).orElseThrow().sku);
    }
    @Test void hu06PublicCatalogSupportsSearch() throws Exception {
        mvc.perform(get("/catalogo").param("q","UrbanStep")).andExpect(status().isOk())
            .andExpect(content().string(containsString("Velocity Runner")));
    }
    @Test void hu07ReceivingStockUpdatesQuantity() {
        Stock v=variant();int before=v.quantity;
        operations.receive(v.product.id,v.location.id,v.size,v.color,2);
        assertEquals(before+2,stocks.findById(v.id).orElseThrow().quantity);
    }
    @Test void hu08PublicDetailDisplaysLocationAndSizes() throws Exception {
        Stock v=variant();mvc.perform(get("/catalogo/{id}",v.product.id)).andExpect(status().isOk())
            .andExpect(content().string(containsString(v.location.name)));
    }
    @Test void hu09DiscontinuedModelCannotBeSold() {
        Stock v=variant();operations.changeStatus(v.product.id,ProductStatus.DESCONTINUADO);
        assertThrows(IllegalArgumentException.class,()->operations.createSale(v.product.id,v.location.id,v.size,v.color,1));
        assertThrows(IllegalArgumentException.class,()->operations.changeStatus(v.product.id,ProductStatus.ACTIVO));
    }
    @Test void hu10WarehouseCanRegisterShelf() {
        String name="Almacén de prueba";
        operations.createLocation(name,"BODEGA","Estante 10");
        assertEquals("Estante 10",locations.findByNameIgnoreCase(name).orElseThrow().shelf);
    }
    @Test void hu11ReceivingStockCreatesMovement() {
        Stock v=variant();operations.receive(v.product.id,v.location.id,v.size,v.color,3);
        assertTrue(movements.findByProductIdOrderByOccurredAtDesc(v.product.id).stream().anyMatch(m->m.type.equals("RECEPCION")));
    }
    @Test void hu12InsufficientTransferPreservesStock() {
        Stock v=variant();Location destination=locations.findAll().stream().filter(l->!l.id.equals(v.location.id)).findFirst().orElseThrow();
        int before=v.quantity;
        assertThrows(IllegalArgumentException.class,()->operations.transfer(v.product.id,v.location.id,destination.id,v.size,v.color,before+1));
        assertEquals(before,stocks.findById(v.id).orElseThrow().quantity);
    }
    @Test void hu12ValidTransferUpdatesBothLocations() {
        Stock v=variant();Location destination=locations.findAll().stream().filter(l->!l.id.equals(v.location.id)).findFirst().orElseThrow();
        int before=v.quantity;
        var targetBefore=stocks.findByProductIdAndLocationIdAndSizeIgnoreCaseAndColorIgnoreCase(v.product.id,destination.id,v.size,v.color).map(s->s.quantity).orElse(0);
        operations.transfer(v.product.id,v.location.id,destination.id,v.size,v.color,1);
        assertEquals(before-1,stocks.findById(v.id).orElseThrow().quantity);
        assertEquals(targetBefore+1,stocks.findByProductIdAndLocationIdAndSizeIgnoreCaseAndColorIgnoreCase(v.product.id,destination.id,v.size,v.color).orElseThrow().quantity);
    }
    @Test void hu13MovementHistoryFilteredByProduct() {
        Stock v=variant();operations.receive(v.product.id,v.location.id,v.size,v.color,1);
        var history=movements.findByProductIdOrderByOccurredAtDesc(v.product.id);
        assertFalse(history.isEmpty());assertTrue(history.stream().allMatch(m->m.product.id.equals(v.product.id)));
    }
    @Test @WithMockUser(roles="BODEGA") void hu13FiltersByVariantAndDate() throws Exception {
        mvc.perform(get("/movimientos").param("size","999").param("color","Inexistente")
            .param("desde","2020-01-01").param("hasta","2030-01-01"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("No hay movimientos con estos filtros")));
    }
    @Test void hu14PendingSaleChangesToPaidAndDecrementsStock() {
        Stock v=variant();int before=v.quantity;Sale s=pending();
        assertEquals(before,stocks.findById(v.id).orElseThrow().quantity);
        operations.pay(s.id,"TARJETA");
        assertEquals(SaleStatus.PAGADA,sales.findById(s.id).orElseThrow().status);
        assertEquals(before-1,stocks.findById(v.id).orElseThrow().quantity);
    }
    @Test void hu14CannotChargeSameSaleTwice() {
        Sale s=paid();assertThrows(IllegalArgumentException.class,()->operations.pay(s.id,"EFECTIVO"));
    }
    @Test void hu02ExpiredTokenCannotResetPassword() throws Exception {
        passwords.request("vendedor@shoetrack.local");
        String file=Files.readString(Path.of("data","recuperacion-local.txt"));
        String token=file.substring(file.lastIndexOf("token=")+6).strip().split("\\s+")[0];
        UserAccount u=users.findByEmailIgnoreCase("vendedor@shoetrack.local").orElseThrow();
        u.resetExpiresAt=java.time.LocalDateTime.now().minusMinutes(31);users.save(u);
        assertFalse(passwords.valid(token));
    }
    @Test void hu02FiveFailedLoginsBlockAccount() throws Exception {
        for(int i=0;i<5;i++)mvc.perform(post("/login").with(csrf())
           .param("username","vendedor@shoetrack.local").param("password","Incorrecta!123"))
           .andExpect(status().is3xxRedirection());
        assertNotNull(users.findByEmailIgnoreCase("vendedor@shoetrack.local").orElseThrow().lockedUntil);
    }
    @Test @WithMockUser(roles="CAJERO") void cashPageOpensForCashier() throws Exception {
        mvc.perform(get("/caja")).andExpect(status().isOk());
    }
    @Test @WithMockUser(roles="VENDEDOR") void cashPageForbiddenForSeller() throws Exception {
        mvc.perform(get("/caja")).andExpect(status().isForbidden());
    }
    @Test void hu07RejectsInvalidReceivingAmount() {
        Stock v=variant();
        assertThrows(IllegalArgumentException.class,()->operations.receive(v.product.id,v.location.id,v.size,v.color,-1));
    }
    @Test @WithMockUser(roles="ADMIN") void allAdministrativeViewsRender() throws Exception {
        for(String route:List.of("/panel","/productos","/inventario","/ubicaciones","/movimientos","/ventas","/caja","/usuarios")) {
            mvc.perform(get(route)).andExpect(status().isOk());
        }
    }
    @Test @WithMockUser(roles="ADMIN") void sprint2DoesNotExposeSprint3Modules() throws Exception {
        mvc.perform(get("/envios")).andExpect(status().isNotFound());
        mvc.perform(get("/garantias")).andExpect(status().isNotFound());
        mvc.perform(get("/auditoria")).andExpect(status().isNotFound());
    }
    @Test void cashClosingPreventsLateChargesAndDuplicateClosing() {
        Sale sale=paid();var closing=operations.closeCash(BigDecimal.ZERO);
        assertEquals(sale.total,closing.cash);
        assertThrows(IllegalArgumentException.class,()->operations.closeCash(BigDecimal.ZERO));
        Sale other=pending();assertThrows(IllegalArgumentException.class,()->operations.pay(other.id,"EFECTIVO"));
    }
}
