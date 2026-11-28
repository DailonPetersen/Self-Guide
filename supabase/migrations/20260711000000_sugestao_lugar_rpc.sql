-- T-045: Fluxo de sugestão de novos pontos
-- RPC atômica que faz a normalização/deduplicação por place_id canônico e
-- registra o voto do usuário, além de trigger que move para 'em_moderacao'
-- ao atingir 10 votos distintos (Decisão 9 / RF-52).

CREATE OR REPLACE FUNCTION public.enviar_sugestao_lugar(
    p_usuario_id uuid,
    p_place_id text,
    p_nome text,
    p_latitude double precision,
    p_longitude double precision
)
RETURNS jsonb
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_ja_no_guia boolean;
    v_sugestao_id uuid;
    v_ja_votou boolean;
BEGIN
    IF auth.uid() IS NULL OR auth.uid() <> p_usuario_id THEN
        RAISE EXCEPTION 'nao_autorizado';
    END IF;

    -- RF-51: place_id já existente na tabela principal interrompe o envio
    SELECT EXISTS (
        SELECT 1 FROM ponto_turistico WHERE place_id = p_place_id
    ) INTO v_ja_no_guia;

    IF v_ja_no_guia THEN
        RETURN jsonb_build_object('status', 'ja_no_guia');
    END IF;

    -- Decisão 11: deduplicação por place_id canônico em sugestoes_usuario
    SELECT id INTO v_sugestao_id
    FROM sugestoes_usuario
    WHERE place_id = p_place_id;

    IF v_sugestao_id IS NULL THEN
        INSERT INTO sugestoes_usuario (
            place_id,
            nome_sugerido,
            geom,
            contador_votos,
            status
        ) VALUES (
            p_place_id,
            p_nome,
            ST_SetSRID(ST_MakePoint(p_longitude, p_latitude), 4326),
            1,
            'aguardando_votos'
        )
        RETURNING id INTO v_sugestao_id;

        INSERT INTO votos_sugestao (sugestao_id, usuario_id)
        VALUES (v_sugestao_id, p_usuario_id);

        RETURN jsonb_build_object('status', 'criado', 'sugestao_id', v_sugestao_id::text);
    ELSE
        SELECT EXISTS (
            SELECT 1 FROM votos_sugestao
            WHERE sugestao_id = v_sugestao_id AND usuario_id = p_usuario_id
        ) INTO v_ja_votou;

        IF v_ja_votou THEN
            RETURN jsonb_build_object('status', 'ja_votou', 'sugestao_id', v_sugestao_id::text);
        END IF;

        INSERT INTO votos_sugestao (sugestao_id, usuario_id)
        VALUES (v_sugestao_id, p_usuario_id);

        UPDATE sugestoes_usuario
        SET contador_votos = contador_votos + 1
        WHERE id = v_sugestao_id;

        RETURN jsonb_build_object('status', 'votou', 'sugestao_id', v_sugestao_id::text);
    END IF;
END;
$$;

REVOKE EXECUTE ON FUNCTION public.enviar_sugestao_lugar(uuid, text, text, double precision, double precision) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.enviar_sugestao_lugar(uuid, text, text, double precision, double precision) TO authenticated;

-- RF-52: ao atingir 10 votos distintos, a sugestão entra em moderação por IA.
-- O disparo do webhook da moderação é feito pelo cron job job_moderar_sugestoes
-- (a cada 30 min) que consome sugestões com status 'em_moderacao'.
CREATE OR REPLACE FUNCTION public.trg_sugestoes_10_votos()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.contador_votos >= 10 AND NEW.status = 'aguardando_votos' THEN
        NEW.status := 'em_moderacao';
    END IF;
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_sugestoes_10_votos ON public.sugestoes_usuario;
CREATE TRIGGER trg_sugestoes_10_votos
    BEFORE INSERT OR UPDATE OF contador_votos ON public.sugestoes_usuario
    FOR EACH ROW
    EXECUTE FUNCTION public.trg_sugestoes_10_votos();
