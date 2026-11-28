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
