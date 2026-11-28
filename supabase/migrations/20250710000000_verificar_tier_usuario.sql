CREATE OR REPLACE FUNCTION verificar_tier_usuario(
    p_usuario_id UUID,
    p_cidade_id TEXT DEFAULT NULL
)
RETURNS TEXT AS $$
DECLARE
    v_tier TEXT := 'free';
    v_vitalicio BOOLEAN := FALSE;
    v_cidade_comprada BOOLEAN := FALSE;
BEGIN
    SELECT EXISTS(
        SELECT 1 FROM compras_usuario
        WHERE usuario_id = p_usuario_id
          AND tipo_compra = 'vitalicio'
          AND status_pagamento = 'confirmado'
    ) INTO v_vitalicio;

    IF v_vitalicio THEN
        RETURN 'vitalicio';
    END IF;

    IF p_cidade_id IS NOT NULL THEN
        SELECT EXISTS(
            SELECT 1 FROM compras_usuario
            WHERE usuario_id = p_usuario_id
              AND tipo_compra = 'cidade'
              AND cidade_id = p_cidade_id
              AND status_pagamento = 'confirmado'
        ) INTO v_cidade_comprada;

        IF v_cidade_comprada THEN
            RETURN 'cidade';
        END IF;
    ELSE
        SELECT EXISTS(
            SELECT 1 FROM compras_usuario
            WHERE usuario_id = p_usuario_id
              AND tipo_compra = 'cidade'
              AND status_pagamento = 'confirmado'
        ) INTO v_cidade_comprada;

        IF v_cidade_comprada THEN
            RETURN 'cidade';
        END IF;
    END IF;

    RETURN 'free';
END;
$$ LANGUAGE plpgsql STABLE SECURITY DEFINER;
