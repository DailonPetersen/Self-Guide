# Execution Log: T-049

**Task:** T-049 - Criar Edge Function de Batch Ingestion com autenticação admin
**Épico:** E11-PainelAdmin
**Data:** 2026-07-11
**Status:** passed

---

## Prompt da Task

Escrever a camada de segurança e verificação de permissões na Edge Function de ingestão de dados, restringindo a execução apenas a contas administrativas (role `admin` no Supabase Auth). Retornar o `job_id` para acompanhamento em tempo real.

## Sugestão de Correção (validação anterior)

Nenhuma. A função `batch-ingestion` ainda não possuía qualquer verificação de autenticação; esta tarefa adiciona a proteção.

## Arquivos Alterados

| Arquivo | Alteração |
|---------|-----------|
| `supabase/functions/batch-ingestion/index.ts` | Adiciona `verificarAdmin` (valida Bearer JWT via `/auth/v1/user` e exige `app_metadata.role = 'admin'`; 403 sem token/não-admin, 401 token inválido). Registra execução em `log_jobs` e retorna `job_id` na resposta. |

## Resultado da Validação

Critério 1 a 9: ✅ PASS — Endpoint protegido por role admin, retorna 403 para não-administradores e `job_id` em caso de sucesso.

## Próxima Task

T-050
