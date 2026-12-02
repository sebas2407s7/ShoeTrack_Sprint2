# ShoeTrack — Cobertura de las 20 historias de usuario

| Historia | Entregable local | Prueba automatizada |
|---|---|---|
| HU-01 | Inicio y cierre de sesión, RBAC | `hu01SeedHasTenRoles`, `hu01LoginPageAccessible` |
| HU-02 | Token único de 30 minutos, recuperación local y bloqueo | `hu02ResetTokenExpiresAfterUse`, `hu02EnforcesPasswordPolicy` |
| HU-03 | Alta, activación, cambio de roles y desactivación | `hu03AdminCanOpenUsers`, `hu03AdminCanChangeRoles` |
| HU-04 | Navegación y acceso según 10 roles | `hu04ClientCannotAccessInternalUsers`, `hu04WarehouseCannotRegisterProduct` |
| HU-05 | Registro de modelo, material, precio y foto por URL | `hu05ManagerCreatesModel` |
| HU-06 | Búsqueda por marca/modelo/precio/talla | `hu06PublicCatalogSupportsSearch` |
| HU-07 | Inventario por talla/color | `hu07ReceivingStockUpdatesQuantity` |
| HU-08 | Ficha técnica y existencias por tienda | `hu08PublicDetailDisplaysLocationAndSizes` |
| HU-09 | Estados ACTIVO/AGOTADO/DESCONTINUADO | `hu09DiscontinuedModelCannotBeSold` |
| HU-10 | Bodega, tienda y estante | `hu10WarehouseCanRegisterShelf` |
| HU-11 | Registro de recepción y movimientos | `hu11ReceivingStockCreatesMovement` |
| HU-12 | Transferencia con validación de saldo | `hu12InsufficientTransferPreservesStock`, `hu12ValidTransferUpdatesBothLocations` |
| HU-13 | Historial de movimientos por producto | `hu13MovementHistoryFilteredByProduct` |
| HU-14 | Órdenes, cobro, comprobante y cierre de caja | `hu14PendingSaleChangesToPaidAndDecrementsStock`, `hu14CannotChargeSameSaleTwice`, `cashClosingPreventsLateChargesAndDuplicateClosing` |


**HU-15 a HU-20:** se entregan en el ZIP independiente del Sprint 3. No hay rutas de despachos, garantías ni auditoría consultable en esta versión.

**CR-001:** será implementada en Sprint 3. Los eventos internos de operaciones quedan registrados para trazabilidad técnica, pero la consulta de auditoría es un objetivo posterior.

Las pruebas incluidas no constituyen evidencia de ejecución mientras no se aporte el resultado de Maven/STS.
