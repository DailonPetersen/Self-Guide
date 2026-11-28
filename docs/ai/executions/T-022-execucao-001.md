# Execution Log: T-022

**Task:** T-022 - Implementar invalidação de cache por content_hash
**Épico:** E5-ConteudoPlayer
**Data:** 2026-07-10
**Status:** passed

---

## Prompt da Task

Implementar invalidação de cache por content_hash: `verificarContentHash` envia pares id/hash para Edge Function, retorna IDs divergentes, e atualiza cache local.

## Arquivos Alterados

| Arquivo | Alteração |
|---------|-----------|
| `shared/src/commonMain/sqldelight/database/PontoLocal.sq` | Adiciona queries `conteudoLocal` e `invalidarPorHash` |
| `shared/src/commonMain/kotlin/repository/PontoTuristicoRepository.kt` | Adiciona `verificarContentHash` na interface |
| `shared/src/commonMain/kotlin/repository/PontosRepositoryImpl.kt` | Implementa `verificarContentHash` e compara `content_hash` em `buscarPontosProximos` |
| Supabase Edge Function | Deploy de `verificar-content-hash` |

## Resultado da Validação

Critério 1: ✅ PASS — `content_hash` declarado em `PontoLocal.sq`
Critério 2: ✅ PASS — `buscarPontosProximos` compara hashes locais vs remotos
Critério 3: ✅ PASS — `invalidarPorHash` atualiza cache local; Edge Function retorna IDs divergentes

## Próxima Task

T-023
