# CR-001 — Autorización de reembolso monetario

## Cambio solicitado

Se agrega una aprobación del **Gerente de Tienda** antes de que el **Cajero** pueda registrar un reembolso. La autorización depende de la existencia de un dictamen técnico previo del Analista de Calidad.

## Flujo esperado

1. Servicio al Cliente radica garantía para una venta PAGADA.
2. Calidad informa el resultado técnico: REPARACION, BAJA o STOCK.
3. Gerencia aprueba el reembolso: estado REEMBOLSO_AUTORIZADO.
4. Caja registra la devolución: estado REEMBOLSADA.
5. Si el dictamen fue STOCK, se reingresa la variante a su ubicación de venta.
6. Cada decisión se registra en la bitácora de auditoría.

## Restricciones

- No se puede reembolsar sin autorización previa.
- No se puede reembolsar dos veces la misma venta.
- La aplicación no realiza transferencia financiera ni devuelve dinero a través de una pasarela.

**Puerta del cambio:** pendiente de aprobación formal del Product Owner.
