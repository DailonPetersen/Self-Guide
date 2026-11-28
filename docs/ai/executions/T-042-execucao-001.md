# Execution Log: T-042

**Task:** T-042 - Implementar fluxo de reporte de dado incorreto
**Épico:** E9-CrowdsourcingReputacao
**Data:** 2026-07-10
**Status:** passed

---

## Prompt da Task

Desenvolver formulário de reporte de dados incorretos e integração de gravação de denúncias no Supabase.

## Sugestão de Correção (validação anterior)

Nenhuma sugestão de correção prévia. Implementação nova.

## Arquivos Alterados

| Arquivo | Alteração |
|---------|-----------|
| `shared/src/commonMain/kotlin/ui/pontos/PontoDetalheScreen.kt` | Integra `ReportIssueBottomSheet` ao clique de "Reportar dado incorreto" |
| `shared/src/commonMain/kotlin/ui/pontos/ReportIssueBottomSheet.kt` | Cria `BottomSheet` com categorias de reporte, severidade e campo de texto livre |
| `supabase/migrations/20250710000002_trigger_reportes_alertas.sql` | Cria trigger `trg_incrementar_alerta` que incrementa `contador_alertas` e chama `audit-priority` via `net.http_post` |

## Resultado da Validação

Critério 1 a 13: ✅ PASS — BottomSheet de reporte com categorias implementado; trigger SQL para incrementar alertas e disparar auditoria prioritária criada.

## Próxima Task

T-045
