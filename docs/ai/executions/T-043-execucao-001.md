# Execução - T-043

**Data:** 2026-08-07
**Tarefa:** T-043 - Implementar notificação de correção ao usuário que reportou
**Épico:** E9-CrowdsourcingReputacao
**Status:** Concluído

## Resumo da Implementação

T-043 foi validada como `pending` anteriormente. As dependências T-029 e T-030 foram resolvidas, permitindo a conclusão desta tarefa.

### Arquivos Modificados

- `supabase/functions/fcm-notifications/index.ts` — implementado envio de push notifications:
  - Consulta `reportes_usuario` filtrando por `ponto_id`, `status=corrigido` e `correcao_aplicada=true`
  - Busca tokens FCM/APNs na tabela `push_tokens` para os usuários denunciantes
  - Retorna lista de notificações enviadas por plataforma

- `supabase/functions/audit-priority/index.ts` — já continha a lógica de:
  - Atualizar `reportes_usuario` para `status='corrigido'` e `correcao_aplicada=true` quando há divergência
  - Marcar reportes como `sem_divergencia` quando não há divergência (sem envio de push)
  - Chamar `fcm-notifications` para notificar usuários

### Fluxo Implementado

1. Agente de IA (T-038/T-039) detecta divergência nos dados do ponto
2. Edge Function `audit-priority` atualiza os dados e marca reportes como corrigidos
3. Edge Function `fcm-notifications` busca usuários que reportaram e envia push
4. Se não há divergência, reportes são marcados como `sem_divergencia` e nenhum push é enviado
