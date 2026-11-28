# SelfGuide — Mapa de Conteúdo (MOC)

Documento central de navegação para o projeto SelfGuide. Use este arquivo para localizar rapidamente qualquer documento, estado ou script relevante.

---

## 1. Estado do Projeto

| Arquivo | Propósito |
|---------|-----------|
| `docs/ai/task-state.json` | **Fonte da verdade** — status de todas as 50 tasks (passed/pending/failed) |
| `docs/ai/validation-results/T-{XXX}.md` | Relatório de validação de cada task com critérios, evidências e sugestão de correção |
| `docs/ai/validation-results/TEMPLATE.md` | Template padrão para criar novos relatórios de validação |

---

## 2. Fluxo de Trabalho (Loop de Execução)

Ordem de consulta para executar uma task:

1. **`docs/ai/task-state.json`** → identificar próxima task `pending` com dependências satisfeitas
2. **`docs/prompts/epic_XX_{nome}.md`** → ler prompt da task e critérios de aceitação
3. **`docs/ai/validation-results/T-{XXX}.md`** → comparar com sugestões de correção já mapeadas
4. **`docs/ai/next-task.ps1`** → script que calcula próxima task pronta para execução
5. **`docs/ai/validate-task.ps1`** → script que valida uma task contra seus critérios
6. **`docs/refinamento/`** → especificações técnicas de referência (schema, geofence, AI agent, etc.)
7. **`docs/planejamento/`** → backlog e requisitos do sistema
8. **Código fonte** → `shared/`, `androidApp/`, `iosApp/`, `supabase/`

---

## 3. Estrutura de Diretórios

| Caminho | Conteúdo |
|---------|----------|
| `docs/prompts/` | Prompts de desenvolvimento por épico (T-001 a T-050) |
| `docs/refinamento/` | Especificações técnicas: schema DB, geofence, AI agent, Supabase guide |
| `docs/planejamento/` | Backlog, requisitos e planejamento macro |
| `docs/requisitos-backlog/` | Documentos de requisitos e task backlog |
| `docs/ai/` | **Núcleo de AI** — task-state, validation-results, scripts PowerShell |
| `shared/` | Módulo KMP shared (commonMain, androidMain, iosMain) |
| `androidApp/` | App Android |
| `iosApp/` | App iOS (Swift/Xcode) |
| `supabase/` | Edge Functions, migrations, config.toml |

---

## 4. Épicos e Tasks

| Épico | Arquivo de Prompts | Tasks |
|-------|-------------------|-------|
| E1-Fundacao | `epic_01_fundacao.md` | T-001 a T-006 |
| E2-AuthPerfil | `epic_02_auth_perfil.md` | T-007 a T-011 |
| E3-Onboarding | `epic_03_onboarding.md` | T-012 a T-015 |
| E4-GeofenceOrchestrator | `epic_04_geofence_orchestrator.md` | T-016 a T-022 |
| E5-ConteudoPlayer | `epic_05_conteudo_player.md` | T-023 a T-028 |
| E6-NotificacoesPush | `epic_06_notificacoes_push.md` | T-029 a T-031 |
| E7-Monetizacao | `epic_07_monetizacao.md` | T-032 a T-035 |
| E8-AgenteIA | `epic_08_agente_ia.md` | T-036 a T-041 |
| E9-CrowdsourcingReputacao | `epic_09_crowdsourcing_reputacao.md` | T-042 a T-045 |
| E10-Internacionalizacao | `epic_10_internacionalizacao.md` | T-046 a T-048 |
| E11-PainelAdmin | `epic_11_painel_admin.md` | T-049 a T-050 |

---

## 5. Scripts de AI

| Script | Propósito |
|--------|-----------|
| `docs/ai/next-task.ps1` | Calcula próxima task `pending` com dependências satisfeitas |
| `docs/ai/validate-task.ps1` | Valida uma task específica contra seus critérios de aceitação |
| `docs/ai/run-loop.ps1` | **Loop automatizado** — executa ciclo completo: next → prompt → validate → update |
| `docs/ai/WORKFLOW.md` | **Documento de workflow** — regras, convenções e fluxo de execução |

## 6. Stack Tecnológico

| Camada | Tecnologia |
|--------|-----------|
| Mobile | Kotlin Multiplatform (Compose Multiplatform) |
| Backend | Supabase (PostgreSQL + PostGIS + pg_cron) |
| Edge Functions | Deno/TypeScript |
| Auth | Supabase Auth (email, Google, Apple) |
| Storage | Supabase Storage (audios/, imagens/) |
| Notificações | FCM (Android) + APNs (iOS) |
| Monetização | Google Play Billing + StoreKit + PIX (gateway) |

## 7. Convenções

- **Tasks:** IDs no formato `T-XXX` (T-001 a T-050)
- **Validações:** Arquivos `docs/ai/validation-results/T-{XXX}.md`
- **Prompts:** Arquivos `docs/prompts/epic_XX_{slug}.md`
- **Execuções:** `docs/ai/executions/T-XXX-execucao-{N}.md`
- **Status:** `passed`, `pending`, `failed`, `blocked`
- **Branching:** Uma branch por task quando necessário
