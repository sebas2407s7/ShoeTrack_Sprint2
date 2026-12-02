> **CORTE SPRINT 2:** ejecutable hasta HU-14; HU-15 a HU-20 no disponibles en esta versión.

# ShoeTrack — Plan técnico local (ADR-001)

## Decisión arquitectónica

Se mantiene **Java 21 + Spring Boot** del documento original y se cambia el almacenamiento de MongoDB remoto a **H2 en archivo local** para cumplir la restricción de no instalar servidores externos. Se sustituye el despliegue Docker/Render por ejecución directa desde STS, el frontend usa Thymeleaf + CSS estático sin CDN. La lógica está organizada por capas `controller`, `service`, `repository`, `domain`, `config`.

## Componentes

```mermaid
flowchart LR
 A[Usuario en navegador local] --> B[Spring MVC + Thymeleaf]
 B --> C[Spring Security - RBAC]
 B --> D[OperationsService]
 D --> E[Spring Data JPA]
 E --> F[(H2 local)]
 D --> G[AuditService]
 G --> F
```

- **Seguridad:** Spring Security con 10 roles, BCrypt, bloqueo por intentos y token local de recuperación.
- **Persistencia:** H2 `jdbc:h2:file:./data/shoetrack`; archivos se crean en primer arranque.
- **Integridad:** transacciones Spring en venta/stock/garantía; @Version en inventario; cadena SHA-256 de eventos de auditoría.
- **Entradas:** formularios POST protegidos por CSRF y servicios con validación de reglas.
- **Red:** Tomcat incluido en Spring Boot limitado a 127.0.0.1, puerto 8080. No exposición pública.

## Rutas del sistema

| Módulo | Ruta | Roles operativos |
|---|---|---|
| Catálogo | `/catalogo` / `/catalogo/{id}` | Público |
| Panel | `/panel` | Autenticado |
| Modelos/estados | `/productos` | Gerente |
| Lotes, transferencias | `/inventario` | Bodega |
| Ubicaciones | `/ubicaciones` | Bodega |
| POS y comprobantes | `/ventas` | Vendedor, Cajero |
| Arqueo y cierre | `/caja` | Cajero |
| Guías | `/envios` | Envíos |
| Garantías | `/garantias` | Servicio, Calidad, Gerente, Cajero |
| Auditoría | `/auditoria` | Auditor, Admin |
| Usuarios | `/usuarios` | Admin |

Todas las rutas usan vistas HTML MVC. El inventario de operaciones disponible está documentado en `docs/sdd/openapi.yaml` con OpenAPI 3.0: describe la interacción con formularios del sistema local y **no** afirma tener API REST pública. El servicio de Spring Boot incorpora Tomcat, limitado a 127.0.0.1 y sin despliegue externo.

**Puerta 2:** pendiente de revisión real por Developers.
