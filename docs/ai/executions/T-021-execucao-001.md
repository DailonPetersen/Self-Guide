# Execution Log: T-021

**Task:** T-021 - Implementar sincronização offline → online
**Épico:** E4-GeofenceOrchestrator
**Data:** 2026-07-10
**Status:** passed

---

## Prompt da Task

Implementar lógica de monitoramento de internet e sincronização de dados pendentes do banco SQLite local com o Supabase.

## Sugestão de Correção (validação anterior)

Implementar `sincronizarPendencias` para ler `pendente_sync=1` do SQLDelight local, aplicar nos endpoints remotos (`/rest/v1/historico_usuario`) e marcar como sincronizado. Adicionar utilitário de conectividade com flow reativo.

## Arquivos Alterados

| Arquivo | Alteração |
|---------|-----------|
| `shared/src/commonMain/kotlin/geofence/ConnectivityService.kt` | Cria `expect class ConnectivityService` com `isConnected: Flow<Boolean>` |
| `shared/src/androidMain/kotlin/geofence/ConnectivityService.android.kt` | Implementa monitoramento via `ConnectivityManager` + `NetworkCallback` |
| `shared/src/iosMain/kotlin/geofence/ConnectivityService.ios.kt` | Implementa monitoramento via `NWPathMonitor` |
| `shared/src/commonMain/kotlin/repository/PontosRepositoryImpl.kt` | Adiciona `sincronizarHistoricoConsumo` que faz POST/PATCH no Supabase REST |
| `shared/src/commonMain/kotlin/repository/PontoTuristicoRepository.kt` | Declara `sincronizarHistoricoConsumo` na interface |
| `shared/src/androidMain/kotlin/geofence/GeofenceManager.android.kt` | Implementa `sincronizarPendencias` e coleta conectividade em `inicializar` |
| `shared/src/iosMain/kotlin/geofence/GeofenceManager.ios.kt` | Implementa `sincronizarPendencias` e coleta conectividade em `inicializar` |
| `shared/src/androidMain/kotlin/di/AuthModule.android.kt` | Adiciona DI para `ConnectivityService` e atualiza construtor de `GeofenceOrchestratorImpl` |
| `shared/src/iosMain/kotlin/di/AuthModule.ios.kt` | Adiciona DI para `ConnectivityService` e atualiza construtor de `GeofenceOrchestratorImpl` |

## Resultado da Validação

Critério 1: ✅ PASS — `sincronizarPendencias` agora delega para `repository.sincronizarHistoricoConsumo`
Critério 2: ✅ PASS — Sync envia POST com `resolution=merge-duplicates` para `/rest/v1/historico_usuario`
Critério 3: ✅ PASS — `ConnectivityService` detecta reconexão e dispara sync automaticamente

## Próxima Task

T-022
