# SelfGuide — Workflow de Execução de Tasks

Este documento define o fluxo operacional para execução automatizada de tasks pela IA.

---

## 1. Visão Geral

O loop segue 8 passos:
1. Ler `task-state.json`
2. Encontrar próxima task `pending` com deps satisfeitas
3. Ler prompt da task em `docs/prompts/`
4. Ler sugestão de correção em `docs/ai/validation-results/T-XXX.md`
5. Implementar/corrigir
6. Validar com `validate-task.ps1`
7. Atualizar `task-state.json`
8. Repetir

Caso haja duvidas na implementação como seguir, busque por mais contexto no arquivos dos diretorios:

- Planejamento:  C:\Projects\self-guide\docs\planejamento\planejamento_micro_saas_tour_guiado.md
- Refinamento: C:\Projects\self-guide\docs\refinamento
- Requisitos: C:\Projects\self-guide\docs\requisitos-backlog

Encontre sempre pela id da task que está sendo implementada ou corrigida.

---

## 2. Estrutura de Diretórios

```
docs/
├── ai/
│   ├── task-state.json          # Estado global das tasks
│   ├── next-task.ps1            # Calcula próxima task pronta
│   ├── validate-task.ps1        # Valida uma task específica
│   ├── run-loop.ps1             # Loop automatizado completo
│   ├── WORKFLOW.md              # Este arquivo
│   ├── validation-results/
│   │   ├── TEMPLATE.md          # Template de validação
│   │   ├── T-001.md ... T-050.md  # Resultados por task
│   └── executions/              # Log de execuções (criar sob demanda)
│       ├── T-020-execution-001.md
│       └── ...
├── prompts/
│   ├── epic_01_fundacao.md
│   ├── epic_02_auth_perfil.md
│   └── ...
├── refinamento/
│   ├── 01_decisions_log.md
│   ├── 02_system_behavior_spec.md
│   └── ...
├── planejamento/
│   └── ...
└── MOC.md                       # Mapa de conteúdo central
```

---

## 3. Regras de Estado

| Status | Significado | Ação |
|--------|-------------|------|
| `passed` | Task concluída e validada | Não executar |
| `pending` | Task pendente/aguardando | **Próxima a executar** |
| `failed` | Task falhou na validação | Reimplementar |
| `blocked` | Task bloqueada por dependência | Aguardar deps |

---

## 4. Scripts Disponíveis

| Script | Uso |
|--------|-----|
| `next-task.ps1` | Lista próxima task pronta |
| `run-loop.ps1 -Summary` | Mostra detalhes da próxima task |
| `run-loop.ps1 -Summary -AutoValidate` | Mostra + valida automaticamente |
| `validate-task.ps1 T-XXX` | Valida task específica |

---

## 5. Fluxo Detalhado

### Passo 1: Identificar próxima task

```powershell
powershell -ExecutionPolicy Bypass -File "docs/ai/run-loop.ps1" -Summary
```

Saída esperada:
- Tasks prontas: T-020, T-021...
- Próxima task: T-020
- Prompt de implementação
- Sugestão de correção (se houver validação anterior)
- Dependências e status

### Passo 2: Implementar

1. Ler prompt da task em `docs/prompts/epic_XX_{slug}.md`
2. Ler sugestão de correção em `docs/ai/validation-results/T-{XXX}.md`
3. Implementar no código fonte (`shared/`, `androidApp/`, `iosApp/`, `supabase/`)

### Passo 3: Validar

```powershell
powershell -ExecutionPolicy Bypass -File "docs/ai/run-loop.ps1" -Summary -AutoValidate
```

Ou manualmente:
```powershell
powershell -ExecutionPolicy Bypass -File "docs/ai/validate-task.ps1" T-020
```

### Passo 4: Atualizar estado

Se validação passar → atualizar `task-state.json`:
```json
"T-020": { "status": "passed", "title": "..." }
```

Se falhar → manter `pending` ou mudar para `failed`.

### Passo 5: Loop

Voltar ao Passo 1.

---

## 6. Convenções de Commit

- Mensagem de commit: `feat: T-XXX — {título da task}`
- Se correção: `fix: T-XXX — {descrição da correção}`
- Sempre referenciar o arquivo `docs/ai/validation-results/T-XXX.md`

---

## 7. Critérios de Aceitação

Cada task possui critérios definidos em `docs/prompts/epic_XX_{slug}.md` na seção:
```
## Prompt para T-XXX: {título}
...
## Critérios de Aceitação e Verificação:
```

A validação compara implementação contra esses critérios.

---

## 8. Execuções / Logs

Para rastrear histórico de execuções:
1. Criar pasta `docs/ai/executions/` se não existir
2. Ao concluir uma task, salvar `docs/ai/executions/T-XXX-execucao-{N}.md` com:
   - Timestamp
   - Prompt utilizado
   - Alterações feitas
   - Resultado da validação
