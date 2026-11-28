# Execução - T-030

**Data:** 2026-08-07
**Tarefa:** T-030 - Configurar APNs (Apple Push Notification service) para iOS
**Épico:** E6-NotificacoesPush
**Status:** Concluído

## Resumo da Implementação

T-030 foi validada como `failed` anteriormente devido a dois problemas:
1. Ausência de arquivo de entitlements APNs no projeto iOS
2. Tabela `push_tokens` não existia no Supabase

### Ações Realizadas

1. **Criação do arquivo de entitlements iOS:**
   - Arquivo: `iosApp/iosApp/iosApp.entitlements`
   - Conteúdo: `aps-environment = development`
   - Referência adicionada no `project.pbxproj` via `CODE_SIGN_ENTITLEMENTS` nas configurações Debug e Release

2. **Atualização do `project.pbxproj`:**
   - Adicionada entrada `PBXFileReference` para `iosApp.entitlements`
   - Adicionado arquivo ao grupo `iosApp`
   - Configurado `CODE_SIGN_ENTITLEMENTS = iosApp/iosApp.entitlements` em Debug e Release

3. **Tabela `push_tokens` no Supabase:**
   - Tabela já existe (criada durante resolução de T-029)
   - Estrutura: id, usuario_id, fcm_token, apns_token, device_platform, data_criacao, data_atualizacao
   - RLS policy `usuarios_proprios_push_tokens` aplicada

### Arquivos Modificados

- `iosApp/iosApp/iosApp.entitlements` (novo)
- `iosApp/iosApp.xcodeproj/project.pbxproj` (atualizado)

### Observações

- O provisioning profile do Apple Developer ainda precisa ter a capability Push Notifications habilitada. Isso é configurado no Apple Developer Portal e não pode ser feito via código.
- O token APNs é capturado corretamente em `AppDelegate.swift` e enviado para o Supabase via `PushTokenStorage`.
