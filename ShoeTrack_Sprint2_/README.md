# ShoeTrack · Sprint 2 — Proyecto independiente

**Entrega:** Proyecto Maven Java 21 + Spring Boot 3 + Spring Security + Thymeleaf + H2 persistente.
**No requiere Supabase, PostgreSQL, MongoDB, Docker ni Internet para guardar datos.** (La primera importación de Maven sí necesita dependencias descargadas).

## Importar en STS / Eclipse

1. Descomprime el ZIP: entra a `ShoeTrack_Sprint2` (carpeta que tiene `pom.xml`).
2. `File > Import > Maven > Existing Maven Projects`. Selecciona la carpeta anterior.
3. JDK **21** y `Maven > Update Project` (forzar actualización si hace falta).
4. `Run As > Spring Boot App` sobre `ShoeTrackApplication.java`.
5. Abre **http://localhost:8082/**. Servidor solo local (127.0.0.1).
6. En Windows, también puedes ejecutar `EJECUTAR_WINDOWS.bat` si tienes `mvn` en PATH.

## Persistencia y configuración

- `src/main/resources/application.properties`: propiedades comunes, perfil y puerto.
- `src/main/resources/application-local.properties`: H2 **en archivo**, `jdbc:h2:file:./data/shoetrack-sprint2`.
- `src/main/resources/application-test.properties`: H2 de memoria para JUnit.
- Los datos quedan guardados en `data/shoetrack-sprint2.mv.db` después de iniciar.
- `src/main/java/.../config/DemoData.java` crea diez cuentas, cuatro modelos y sus existencias iniciales ficticias una sola vez.
- Los archivos de base de datos `.mv.db` no se comparten entre Sprints; cada paquete se puede abrir y demostrar de forma independiente.
- Consola H2 deshabilitada por seguridad. `docs/CONSULTAS_H2.sql` incluye consultas para verificar inventario y datos de prueba.

## Alcance

**Sprint 2 (HU-09 a HU-14):** estados del producto, bodegas/estantes, recepción, transferencias con validación, movimientos, creación y cobro de ventas, comprobante interno, arqueo y cierre de caja.

**Sprint 3:** NO incluido en este paquete: despachos, seguimiento, garantías, dictámenes, aprobación de reembolso y auditoría consultable.

## Credenciales de demostración

Contraseña de todas las cuentas: `Demo1234!`

`admin@shoetrack.local`, `gerente@shoetrack.local`, `vendedor@shoetrack.local`, `cajero@shoetrack.local`,
`bodega@shoetrack.local`, `envios@shoetrack.local`, `servicio@shoetrack.local`,
`calidad@shoetrack.local`, `auditor@shoetrack.local`, `cliente@shoetrack.local`.

Estos correos son ficticios; envios/servicio/calidad no tienen módulos de operación en Sprint 2.

## Ejecutar pruebas

Con JDK 21 y Maven: `mvn clean test` y `mvn spring-boot:run`.
Las pruebas utilizan H2 temporal, no modifican la base de datos local.

## Documentación de la entrega

- `docs/ENTREGA_SPRINT_2.docx` — alcance, diagrama conceptual, configuración, casos de prueba y sustentación.
- `docs/DIAGRAMA_H2.mmd` — relaciones de entidades expresadas en Mermaid.
- `docs/CONSULTAS_H2.sql` — consultas de verificación de las tablas.
- `docs/sdd` — especificaciones, alcance, criterios y backlog.

**Nota de alcance:** el plan original proponía MongoDB, Docker y Render. Siguiendo la solicitud actual se usa H2 local en ambos ZIP. Este cambio está documentado como ADR-002 y requiere validación del docente para reemplazar la tecnología del plan base.

**Estado de verificación:** se revisaron fuentes y recursos; la ejecución de Maven y las pruebas de integración deben comprobarse en el equipo con dependencias Maven. No presentar resultados de pruebas o aprobación docente que no se hayan realizado.
