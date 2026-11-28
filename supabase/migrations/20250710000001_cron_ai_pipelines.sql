CREATE OR REPLACE FUNCTION public.trigger_audit_daily()
RETURNS void LANGUAGE plpgsql SECURITY DEFINER AS $$
DECLARE
    v_url text := 'https://pyfqdfyujlufzuxnzhve.supabase.co/functions/v1/audit-daily';
BEGIN
    PERFORM net.http_post(
        url := v_url,
        body := '{}'::jsonb,
        params := '{}'::jsonb,
        headers := '{"Content-Type": "application/json", "Authorization": "Bearer ' || current_setting('app.service_role_key', true) || '"}'::jsonb,
        timeout_milliseconds := 30000
    );
END;
$$;

CREATE OR REPLACE FUNCTION public.trigger_moderate_suggestions()
RETURNS void LANGUAGE plpgsql SECURITY DEFINER AS $$
DECLARE
    v_url text := 'https://pyfqdfyujlufzuxnzhve.supabase.co/functions/v1/moderate-suggestions';
BEGIN
    PERFORM net.http_post(
        url := v_url,
        body := '{}'::jsonb,
        params := '{}'::jsonb,
        headers := '{"Content-Type": "application/json", "Authorization": "Bearer ' || current_setting('app.service_role_key', true) || '"}'::jsonb,
        timeout_milliseconds := 30000
    );
END;
$$;

SELECT cron.schedule('job_auditoria_diaria', '0 2 * * *', 'SELECT public.trigger_audit_daily()');
SELECT cron.schedule('job_moderar_sugestoes', '*/30 * * * *', 'SELECT public.trigger_moderate_suggestions()');
