# ShoeTrack — Especificación SDD v1.0

## Alcance
Aplicación web local de calzado: catálogo, lotes por talla/color/ubicación, ventas, pagos simulados, comprobantes internos, traslados, envíos, garantías, autorizaciones, auditoría y cierre de caja. Tecnología Java 21 + Spring Boot + Thymeleaf + H2 embebida. Datos iniciales ficticios.

## Limitaciones acordadas
La solicitud de ejecución local excluye Docker, Render, servidor MongoDB, correos SMTP reales, pagos bancarios reales y cualquier despliegue externo. El cambio tecnológico no equivale a cumplir la parte de infraestructura original del documento. No se recopilan datos reales de compradores.

## Historias y criterios de aceptación Given/When/Then
La referencia completa contiene veinte historias; aquí quedan implementadas HU-01 a HU-14. Las pruebas se incluyen como casos automatizados, sin atribuirles una ejecución de Maven que no se ha demostrado.

### HU-01 — Todos
**Requisito EARS REQ-SHOE-001:** CUANDO se solicite «iniciar y cerrar sesión con credenciales y rol asignado», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** una persona autenticada, **cuando**  ingresa credenciales válidas, **entonces**  puede ver el panel autorizado y cerrar sesión.

**Prueba prevista:** `ShoeTrackTests.hu01LoginPageAccessible`.

### HU-02 — Todos
**Requisito EARS REQ-SHOE-002:** CUANDO se solicite «restablecer contraseña con token local de 30 minutos y un solo uso», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** una cuenta ficticia válida, **cuando**  utiliza el enlace antes de 30 minutos, **entonces**  modifica la contraseña y el token queda inutilizado.

**Prueba prevista:** `ShoeTrackTests.hu02ResetTokenExpiresAfterUse`.

### HU-03 — Administrador
**Requisito EARS REQ-SHOE-003:** CUANDO se solicite «crear, cambiar rol, activar o desactivar una cuenta», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** un administrador autenticado, **cuando**  modifica un rol, **entonces**  el usuario tiene el nuevo rol y se registra la acción.

**Prueba prevista:** `ShoeTrackTests.hu03AdminCanChangeRoles`.

### HU-04 — Todos
**Requisito EARS REQ-SHOE-004:** CUANDO se solicite «mostrar menú según permiso y bloquear rutas no permitidas», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** un cliente autenticado, **cuando**  intenta entrar a usuarios, **entonces**  obtiene HTTP 403.

**Prueba prevista:** `ShoeTrackTests.hu04ClientCannotAccessInternalUsers`.

### HU-05 — Gerente
**Requisito EARS REQ-SHOE-005:** CUANDO se solicite «registrar modelo con sku, marca, material, precio y foto opcional», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** un gerente, **cuando**  registra un SKU no repetido, **entonces**  el producto se guarda.

**Prueba prevista:** `ShoeTrackTests.hu05ManagerCreatesModel`.

### HU-06 — Todos
**Requisito EARS REQ-SHOE-006:** CUANDO se solicite «buscar por modelo, marca, precio y talla disponible», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** una persona en catálogo, **cuando**  busca una marca, **entonces**  ve modelos que coinciden.

**Prueba prevista:** `ShoeTrackTests.hu06PublicCatalogSupportsSearch`.

### HU-07 — Bodega
**Requisito EARS REQ-SHOE-007:** CUANDO se solicite «ingresar lote de calzado con talla, color y unidades», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** un encargado de bodega, **cuando**  recibe dos unidades, **entonces**  aumenta ese inventario.

**Prueba prevista:** `ShoeTrackTests.hu07ReceivingStockUpdatesQuantity`.

### HU-08 — Todos
**Requisito EARS REQ-SHOE-008:** CUANDO se solicite «consultar ficha técnica y existencias en tiendas», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** un modelo válido, **cuando**  se abre su ficha, **entonces**  muestra inventario y ubicación.

**Prueba prevista:** `ShoeTrackTests.hu08PublicDetailDisplaysLocationAndSizes`.

### HU-09 — Gerente
**Requisito EARS REQ-SHOE-009:** CUANDO se solicite «modificar estado activo/agotado/descontinuado», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** un modelo descontinuado, **cuando**  se intenta vender o reactivar, **entonces**  se rechaza.

**Prueba prevista:** `ShoeTrackTests.hu09DiscontinuedModelCannotBeSold`.

### HU-10 — Bodega
**Requisito EARS REQ-SHOE-010:** CUANDO se solicite «registrar bodegas, tiendas y estantes de almacenamiento», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** un responsable de bodega, **cuando**  registra ubicación y estante, **entonces**  se conservan ambos datos.

**Prueba prevista:** `ShoeTrackTests.hu10WarehouseCanRegisterShelf`.

### HU-11 — Bodega
**Requisito EARS REQ-SHOE-011:** CUANDO se solicite «recepción formal de lotes de fábrica», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** una recepción válida, **cuando**  aumenta el stock, **entonces**  crea movimiento auditable.

**Prueba prevista:** `ShoeTrackTests.hu11ReceivingStockCreatesMovement`.

### HU-12 — Bodega
**Requisito EARS REQ-SHOE-012:** CUANDO se solicite «transferir existencias entre bodegas con validación de saldo», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** stock insuficiente en origen, **cuando**  se pide exceso, **entonces**  se rechaza sin descuento.

**Prueba prevista:** `ShoeTrackTests.hu12InsufficientTransferPreservesStock`.

### HU-13 — Todos
**Requisito EARS REQ-SHOE-013:** CUANDO se solicite «consultar movimientos de un producto por fecha y variante», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** un producto con movimiento, **cuando**  se consulta historial por producto, **entonces**  solo devuelve sus registros.

**Prueba prevista:** `ShoeTrackTests.hu13MovementHistoryFilteredByProduct`.

### HU-14 — Vendedor y Cajero
**Requisito EARS REQ-SHOE-014:** CUANDO se solicite «registrar venta y cobrar descontando existencias», el sistema DEBERÁ respetar el rol, validar los datos y conservar la trazabilidad aplicable.

**Dado** una venta pendiente, **cuando**  Caja cobra, **entonces**  queda PAGADA y disminuye stock una sola vez.

**Prueba prevista:** `ShoeTrackTests.hu14PendingSaleChangesToPaidAndDecrementsStock`.

## Próximo incremento: Sprint 3
HU-15 a HU-20, los despachos, las garantías, el dictamen de calidad, la auditoría consultable y CR-001 están fuera del alcance funcional del Sprint 2 y se entregan en un paquete separado.

## Reglas transversales
- El control de acceso no depende de ocultar botones: cada operación comprueba el rol.
- Las contraseñas se almacenan con BCrypt y deben incluir mayúscula, minúscula, número y símbolo.
- La recuperación usa un token SHA-256 de un solo uso con caducidad de 30 minutos; se escribe un enlace en archivo local para evitar SMTP.
- Cinco intentos fallidos dentro de una hora bloquean durante una hora.
- El cierre de caja diario compara efectivo registrado y contado; los cobros del día posteriores al cierre se rechazan.
- Un producto DESCONTINUADO no vuelve a activarse ni admite nuevos movimientos por recepción/transferencia/venta.
- Las transferencias y cobros son transaccionales. Los movimientos registran usuario y fecha UTC.
- Los eventos básicos de operaciones se registran internamente; la consulta de auditoría verificable es parte del Sprint 3.

**Puerta 1:** pendiente de validación y firma real del Product Owner.
