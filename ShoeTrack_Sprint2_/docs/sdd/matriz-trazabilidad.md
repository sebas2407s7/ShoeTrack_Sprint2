# ShoeTrack — Matriz de trazabilidad SDD

Esta matriz identifica archivo fuente y prueba asociada. No se inventan hash de commits ni resultados de ejecución.

| Requisito | Historia | Criterio / archivo | Prueba JUnit 5 | Commit |
|---|---|---|---|---|
| REQ-SHOE-001 | HU-01 | `config/SecurityConfig.java` | `ShoeTrackTests.hu01LoginPageAccessible` | No registrado |
| REQ-SHOE-002 | HU-02 | `service/PasswordResetService.java` | `ShoeTrackTests.hu02ResetTokenExpiresAfterUse` | No registrado |
| REQ-SHOE-003 | HU-03 | `controller/WebController.java` | `ShoeTrackTests.hu03AdminCanChangeRoles` | No registrado |
| REQ-SHOE-004 | HU-04 | `config/SecurityConfig.java` | `ShoeTrackTests.hu04ClientCannotAccessInternalUsers` | No registrado |
| REQ-SHOE-005 | HU-05 | `service/OperationsService.java` | `ShoeTrackTests.hu05ManagerCreatesModel` | No registrado |
| REQ-SHOE-006 | HU-06 | `controller/WebController.java` | `ShoeTrackTests.hu06PublicCatalogSupportsSearch` | No registrado |
| REQ-SHOE-007 | HU-07 | `service/OperationsService.java` | `ShoeTrackTests.hu07ReceivingStockUpdatesQuantity` | No registrado |
| REQ-SHOE-008 | HU-08 | `controller/WebController.java` | `ShoeTrackTests.hu08PublicDetailDisplaysLocationAndSizes` | No registrado |
| REQ-SHOE-009 | HU-09 | `service/OperationsService.java` | `ShoeTrackTests.hu09DiscontinuedModelCannotBeSold` | No registrado |
| REQ-SHOE-010 | HU-10 | `domain/Location.java` | `ShoeTrackTests.hu10WarehouseCanRegisterShelf` | No registrado |
| REQ-SHOE-011 | HU-11 | `domain/StockMovement.java` | `ShoeTrackTests.hu11ReceivingStockCreatesMovement` | No registrado |
| REQ-SHOE-012 | HU-12 | `service/OperationsService.java` | `ShoeTrackTests.hu12InsufficientTransferPreservesStock` | No registrado |
| REQ-SHOE-013 | HU-13 | `repository/StockMovementRepository.java` | `ShoeTrackTests.hu13MovementHistoryFilteredByProduct` | No registrado |
| REQ-SHOE-014 | HU-14 | `service/OperationsService.java` | `ShoeTrackTests.hu14PendingSaleChangesToPaidAndDecrementsStock` | No registrado |
| REQ-SHOE-015 | HU-15 | `service/OperationsService.java` | `ShoeTrackTests.hu15ShipmentNeedsPaidSale` | No registrado |
| REQ-SHOE-016 | HU-16 | `service/OperationsService.java` | `ShoeTrackTests.hu16ShipmentStagesMustAdvanceInOrder` | No registrado |
| REQ-SHOE-017 | HU-17 | `service/OperationsService.java` | `ShoeTrackTests.hu17CreateWarrantyOnPaidSale` | No registrado |
| REQ-SHOE-018 | HU-18 | `service/OperationsService.java` | `ShoeTrackTests.hu18QualityRegistersVerdict` | No registrado |
| REQ-SHOE-019 | HU-19 | `service/AuditService.java` | `ShoeTrackTests.hu19AuditAcceptsDateFilters` | No registrado |
| REQ-SHOE-020 | HU-20 | `controller/WebController.java` | `ShoeTrackTests.hu20CustomerCanOnlyBrowseCatalog` | No registrado |

**CR-001:** aprobación de Gerencia antes de devolución: `OperationsService.approveRefund/executeRefund`; pruebas `cr001RefundCannotBypassManagerApproval`, `cr001ApprovedRefundRestoresStockWhenVerdictStock`.
