CREATE OR REPLACE FUNCTION public.incrementar_alerta_e_auditar()
RETURNS TRIGGER AS $$
DECLARE
    v_ponto_id uuid := NEW.ponto_id;
    v_severidade text := NEW.severidade;
    v_contador int;
    v_threshold int;
    v_url text := 'https://pyfqdfyujlufzuxnzhve.supabase.co/functions/v1/audit-priority';
    v_key text;
    v_existing_id uuid;
BEGIN
    SELECT id INTO v_existing_id FROM public.controle_erros WHERE ponto_id = v_ponto_id LIMIT 1;

    IF v_existing_id IS NOT NULL THEN
        UPDATE public.controle_erros
        SET contador_alertas = contador_alertas + 1,
            data_ultimo_alerta = now()
        WHERE id = v_existing_id;
    ELSE
        INSERT INTO public.controle_erros (ponto_id, contador_alertas, data_ultimo_alerta, data_criacao)
        VALUES (v_ponto_id, 1, now(), now());
    END IF;

    SELECT contador_alertas INTO v_contador
    FROM public.controle_erros
    WHERE ponto_id = v_ponto_id;

    SELECT CASE v_severidade
        WHEN 'critica' THEN 1
        WHEN 'alta' THEN 3
        WHEN 'media' THEN 5
        WHEN 'baixa' THEN 10
        ELSE 10
    END INTO v_threshold;

    IF v_contador >= v_threshold THEN
        v_key := current_setting('app.service_role_key', true);
        IF v_key IS NOT NULL THEN
            PERFORM net.http_post(
                url := v_url,
                body := jsonb_build_object('pontoId', v_ponto_id),
                params := '{}'::jsonb,
                headers := jsonb_build_object(
                    'Content-Type', 'application/json',
                    'Authorization', 'Bearer ' || v_key
                ),
                timeout_milliseconds := 30000
            );
        END IF;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

DROP TRIGGER IF EXISTS trg_incrementar_alerta ON public.reportes_usuario;
CREATE TRIGGER trg_incrementar_alerta
AFTER INSERT ON public.reportes_usuario
FOR EACH ROW EXECUTE FUNCTION public.incrementar_alerta_e_auditar();
