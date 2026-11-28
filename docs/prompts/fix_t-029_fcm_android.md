# Prompt de Ajuste — T-029: Configurar FCM para Android

**Status atual:** ❌ failed  
**Dependência bloqueante:** T-006 (failed)  
**Tarefas relacionadas que deveriam ter coberto este work:** T-002 (DDL completo todas tabelas), T-003 (RLS)

---

## Problema Identificado

A tabela `push_tokens` não existe no Supabase. Ela é referenciada por `SupabaseAuthRepository.savePendingPushToken()` quando o app faz login, gerando erro 404 em runtime. A migration `supabase/migrations/20260630194800_add_push_tokens.sql` existe no projeto mas nunca foi aplicada ao banco de dados.

Além disso, o índice de tabelas do Supabase atual confirma ausência total de qualquer tabela relacionada a push tokens:

```sql
SELECT table_name FROM information_schema.tables
WHERE table_schema = 'public' AND table_name LIKE '%push%';
```

Retorna zero linhas.

---

## Objetivo

Aplicar a migration faltante e garantir que o fluxo completo de FCM compile e persista tokens com sucesso.

---

## Instruções de Implementação

### Passo 1: Aplicar a migration pendente

Verifique se a migration `supabase/migrations/20260630194800_add_push_tokens.sql` já consta no histórico de migrations aplicadas do Supabase. Se não constar, execute-a no banco de produção via SQL Editor ou ferramenta de migrations:

```sql
CREATE TABLE push_tokens (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    usuario_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    fcm_token TEXT,
    apns_token TEXT,
    device_platform VARCHAR(20) NOT NULL,
    data_criacao TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    data_atualizacao TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_push_tokens_usuario ON push_tokens (usuario_id);
CREATE INDEX idx_push_tokens_platform ON push_tokens (device_platform);

CREATE TRIGGER trg_push_tokens_atualizacao
    BEFORE UPDATE ON push_tokens
    FOR EACH ROW EXECUTE FUNCTION trigger_atualizar_timestamp();

ALTER TABLE push_tokens ENABLE ROW LEVEL SECURITY;

CREATE POLICY "usuarios_proprios_push_tokens" ON push_tokens
    FOR ALL USING (auth.uid() = usuario_id);
```

### Passo 2: Verificar dependência do T-006

O `androidApp/build.gradle.kts` referencia `libs.firebase.messaging` e o arquivo `google-services.json` está presente. Porém, se o Gradle não compilar por causa do T-006 (falta de ambiente Java/KMP), o `MyFirebaseMessagingService.kt` não é empacotado e a integração FCM não funciona. Corrija T-006 primeiro para garantir que o build Android produza um APK válido.

---

## Notas

- **T-002 (DDL completo)** deveria ter criado todas as tabelas, incluindo `push_tokens`, mas essa tabela foi definida em uma migration posterior separada.
- **T-003 (RLS)** não abrangeu `push_tokens` porque a tabela não existia no banco quando RLS foi configurado.
- Portanto, T-029 e a sua validação dependem de aplicar a migration pendente E resolver a dependência do T-006.

---

## Critérios de Aceitação e Verificação (revalidação)

1. Tabela `push_tokens` existe no Supabase com colunas `id`, `usuario_id`, `fcm_token`, `apns_token`, `device_platform`, `data_criacao`, `data_atualizacao`.
2. Índices `idx_push_tokens_usuario` e `idx_push_tokens_platform` criados.
3. RLS habilitado com policy `usuarios_proprios_push_tokens`.
4. `androidApp` compila com sucesso (`./gradlew assemble`).
5. Ao fazer login, o Logcat exibe token FCM e o registro é inserido em `push_tokens` sem erro 404.
