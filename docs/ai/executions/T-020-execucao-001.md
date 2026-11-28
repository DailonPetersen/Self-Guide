# Execution Log: T-020

**Task:** T-020 - Implementar lógica de cache de substitutos offline (5 pontos extras)
**Épico:** E4-GeofenceOrchestrator
**Data:** 2026-07-10
**Status:** passed

---

## Prompt da Task

Implementar lógica de gerenciamento e preenchimento de geofences usando os pontos substitutos do cache local caso o usuário consuma pontos offline. No método `marcarConsumido`, marcar consumido no banco, consultar próximo substituto, atualizar `is_ativo = 1` e `rank`, registrar nova geofence nativa, e atualizar `EstadoGeofences`.

## Sugestão de Correção (validação anterior)

Implementar método `carregarSubstitutosExtra` no `GeofenceOrchestratorImpl` que consulta e mantém 5 pontos `is_ativo=0` pré-carregados. Garantir que `pontosSubstitutos` seja populado na inicialização e recarregado após marcação de consumo.

## Arquivos Alterados

| Arquivo | Alteração |
|---------|-----------|
| `shared/src/commonMain/sqldelight/database/PontoLocal.sq` | Adiciona query `moverSubstitutoParaAtivo` com parâmetro `rank` |
| `shared/src/androidMain/kotlin/geofence/GeofenceManager.android.kt` | Integra `LocalDatabase` ao construtor; corrige `marcarConsumido` para promover substituto via `proximoSubstituto()` + `moverSubstitutoParaAtivo()` e atualizar estado |
| `shared/src/iosMain/kotlin/geofence/GeofenceManager.ios.kt` | Integra `LocalDatabase` ao construtor; corrige `marcarConsumido` para promover substituto via `proximoSubstituto()` + `moverSubstitutoParaAtivo()` e atualizar estado |
| `shared/src/commonMain/kotlin/repository/PontosRepositoryImpl.kt` | Fallback offline agora retorna `ativos + substitutos` |
| `shared/src/commonMain/kotlin/database/PontoLocalExtensions.kt` | Cria extensão `toPontoTuristico()` |
| `shared/src/androidMain/kotlin/di/AuthModule.android.kt` | Adiciona DI para `LocalDatabase`, `PontosRepository` e `GeofenceOrchestratorImpl` |
| `shared/src/iosMain/kotlin/di/AuthModule.ios.kt` | Adiciona DI para `LocalDatabase`, `PontosRepository` e `GeofenceOrchestratorImpl` |

## Resultado da Validação

Critério 1: ✅ PASS — GeofenceOrchestrator separa e mantém pontossubstitutos extras no EstadoGeofences
Critério 2: ✅ PASS — SQLDelight schema suporta substitutos com queries `substitutos` e `proximoSubstituto`
Critério 3: ✅ PASS — `marcarConsumido` promove substituto via banco local, registra nova geofence nativa e atualiza estado

## Próxima Task

T-021
