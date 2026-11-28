# Execution Log: T-028

**Task:** T-028 - Implementar pré-download de áudios (Modo Offline)
**Épico:** E5-ConteudoPlayer
**Data:** 2026-07-10
**Status:** passed

---

## Prompt da Task

Implementar pré-download de áudios (Modo Offline).

## Sugestão de Correção (validação anterior)

- Conectar `iniciarDownloadParaPontos` ao fluxo de pós-onboarding quando `DownloadMode=OFFLINE`.
- Após download, atualizar colunas `audio_*_cached` e `data_cache` no SQLDelight.
- Considerar worker `WorkManager`/`BackgroundTasks` para download em background.

## Arquivos Alterados

| Arquivo | Alteração |
|---------|-----------|
| `shared/src/commonMain/kotlin/audio/AudioDownloadManager.kt` | Adiciona `enum class DownloadMode { ECONOMICO, OFFLINE }` |
| `shared/src/commonMain/kotlin/audio/AppSettings.kt` | Cria `expect class AppSettings` com persistência de modo e versão de áudio |
| `shared/src/commonMain/sqldelight/database/PontoLocal.sq` | Adiciona `marcarAudioRapidoCacheado` e `marcarAudioCompletoCacheado` |
| `shared/src/androidMain/kotlin/audio/AppSettings.android.kt` | Implementa `AppSettings` via `AndroidPreferences` |
| `shared/src/iosMain/kotlin/audio/AppSettings.ios.kt` | Implementa `AppSettings` via `NSUserDefaults` |
| `shared/src/androidMain/kotlin/geofence/GeofenceManager.android.kt` | Dispara download após `inicializar` e limpa audios em `recalcularPorDeslocamento` |
| `shared/src/iosMain/kotlin/geofence/GeofenceManager.ios.kt` | Dispara download após `inicializar` e limpa audios em `recalcularPorDeslocamento` |
| `shared/src/androidMain/kotlin/di/AuthModule.android.kt` | Atualiza DI para `AudioDownloadManager`, `AppSettings` e novos params de `GeofenceOrchestratorImpl` |
| `shared/src/iosMain/kotlin/di/AuthModule.ios.kt` | Atualiza DI para `AppSettings` e novos params de `GeofenceOrchestratorImpl` |

## Resultado da Validação

Critério 1: ✅ PASS — `AudioDownloadManager` suporta Modo Offline com progresso e trigger automático pós-inicialização
Critério 2: ✅ PASS — Pré-download dos 20 pontos é disparado automaticamente quando `DownloadMode=OFFLINE`
Critério 3: ✅ PASS — Após download, colunas `audio_rapido_cached` / `audio_completo_cached` e `data_cache` são atualizadas no SQLDelight local

## Próxima Task

T-032
