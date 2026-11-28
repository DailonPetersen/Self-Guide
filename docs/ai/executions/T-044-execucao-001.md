# Execução - T-044

**Data:** 2026-08-07
**Tarefa:** T-044 - Implementar sistema de reputação e badges
**Épico:** E9-CrowdsourcingReputacao
**Status:** Concluído

## Resumo da Implementação

T-044 foi validada como `pending` anteriormente. As dependências T-043 e T-029/T-030 foram resolvidas, permitindo a conclusão.

### Arquivos Modificados/Criados

- `supabase/functions/fcm-notifications/index.ts` — implementado envio de push notifications para usuários que reportaram
- `shared/src/commonMain/kotlin/model/Reputacao.kt` — modelos `ReputacaoUsuario` e `Badge`
- `shared/src/commonMain/kotlin/repository/ReputacaoRepository.kt` — interface do repositório
- `shared/src/commonMain/kotlin/repository/ReputacaoRepositoryImpl.kt` — implementação que consulta `reputacao_usuario`
- `shared/src/commonMain/kotlin/ui/perfil/PerfilScreen.kt` — atualizado para exibir badges reais e pontos de reputação
- `shared/src/commonMain/kotlin/navigation/AppNavigation.kt` — adicionado `reputacaoRepository`
- `shared/src/commonMain/kotlin/ComposeApp.kt` — recebe `reputacaoRepository`
- `androidApp/src/main/java/com/selfguide/android/MainActivity.kt` — injeta `reputacaoRepository` via Koin
- `shared/src/androidMain/kotlin/di/AuthModule.android.kt` — adiciona `ReputacaoRepository` no módulo Koin

### Trigger SQL Criado

- `trg_atualizar_reputacao` — trigger AFTER UPDATE em `reportes_usuario` que incrementa `pontos_reputacao` (+10) e `total_reportes_validos` (+1) quando `status='corrigido'` e `correcao_aplicada=TRUE`

### Badges Implementados

- Explorador Atento: >= 1 reporte válido
- Guardião da Cidade: >= 5 reportes válidos
- Curador Oficial: >= 20 reportes válidos
