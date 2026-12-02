# ShoeTrack — Constitución SDD (versión local académica)

**Objetivo del producto:** ningún par de zapatos debe perder su trazabilidad desde la recepción hasta venta, despacho y garantía. Las acciones se realizan según los permisos de cada rol y quedan en una bitácora verificable.

## Principios

1. El código y los criterios de aceptación se corresponden: no se añaden funciones sin necesidad definida.
2. Todas las operaciones que aumentan o disminuyen stock ejecutan dentro de una transacción de base de datos.
3. No se permite stock negativo, transferencias de origen a destino idéntico ni venta de modelos descontinuados.
4. Los reembolsos monetarios requieren previamente el visto bueno del Gerente de Tienda (CR-001).
5. Las credenciales se almacenan hasheadas; la aplicación aplica control de acceso a cada operación, además del menú.
6. La aplicación de demostración contiene únicamente datos ficticios; nunca se debe cargar información real sin política de tratamiento y evaluación de riesgos conforme a Ley 1581 de 2012.
7. El entorno es local: Java 21, Spring Boot 3.x, JPA, H2 embebido, Thymeleaf y CSS estático. No hay Docker, Render, MongoDB ni servicios externos.
8. Las revisiones por pares, autorizaciones del Product Owner y resultados de pruebas solo se darán por realizadas cuando existan actas o evidencias reales.

**Estado Puerta 0:** propuesta entregada; revisión humana del equipo pendiente.
