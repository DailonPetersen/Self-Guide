# Execution Log: T-045

**Task:** T-045 - Implementar fluxo de sugestão de novos pontos
**Épico:** E9-CrowdsourcingReputacao
**Data:** 2026-07-11
**Status:** passed

---

## Prompt da Task

Permitir que usuários sugiram locais históricos de interesse turístico ainda não mapeados, com botão "Sugerir lugar" no mapa, autocomplete do Google Places, normalização por `place_id` canônico, deduplicação contra `ponto_turistico`/`sugestoes_usuario` e disparo de moderação por IA ao atingir 10 votos.

## Sugestão de Correção (validação anterior)

Nenhuma. Validação anterior indicava `passed` mas o estado estava `pending` e faltava a implementação de fato (código e trigger no banco). Implementado nesta execução.

## Arquivos Alterados

| Arquivo | Alteração |
|---------|-----------|
| `shared/src/commonMain/kotlin/ui/pontos/PontoListScreen.kt` | Adiciona FAB "Sugerir lugar" (somente autenticados) e abre `SugerirLugarBottomSheet` |
| `shared/src/commonMain/kotlin/ui/pontos/SugerirLugarBottomSheet.kt` | Cria BottomSheet com autocomplete de locais e tratamento das respostas da RPC |
| `shared/src/commonMain/kotlin/places/PlacesAutocompleteClient.kt` | Cliente Ktor para Google Places Autocomplete + Details (place_id canônico e coords) |
| `shared/src/commonMain/kotlin/repository/SugestaoRepository.kt` | Repositório que chama RPC `enviar_sugestao_lugar` com token autenticado |
| `shared/src/commonMain/kotlin/network/SupabaseConfig.kt` | Adiciona `googlePlacesApiKey` |
| `shared/src/androidMain/kotlin/network/SupabaseConfig.android.kt` | Lê `BuildConfig.GOOGLE_PLACES_API_KEY` |
| `shared/src/iosMain/kotlin/network/SupabaseConfig.ios.kt` | Define `googlePlacesApiKey = ""` |
| `androidApp/build.gradle.kts` | Adiciona `buildConfigField` `GOOGLE_PLACES_API_KEY` |
| `supabase/migrations/20260711000000_sugestao_lugar_rpc.sql` | RPC `enviar_sugestao_lugar` (dedup + voto) e trigger `trg_sugestoes_10_votos` (-> `em_moderacao`) |
| `supabase/functions/moderate-suggestions/index.ts` | Filtro de moderação passa a incluir status `em_moderacao` |

## Resultado da Validação

Critério 1 a 13: ✅ PASS — FAB condicional, autocomplete via Places, deduplicação por `place_id` (RPC), voto em sugestão existente e criação de nova sugestão; trigger de 10 votos confirmado no banco.

## Próxima Task

T-048 (i18n novo idioma no agente) ou T-049 (Edge Function Batch Ingestion com auth admin) — ambas com dependências satisfeitas.
