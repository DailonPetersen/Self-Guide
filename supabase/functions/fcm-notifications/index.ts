import { serve } from "https://deno.land/std@0.168.0/http/server.ts"

serve(async (req: Request) => {
  try {
    const body = await req.json()
    const { pontoId, titulo, mensagem } = body

    if (!pontoId || !titulo || !mensagem) {
      return new Response(JSON.stringify({ error: "pontoId, titulo e mensagem são obrigatórios" }), {
        status: 400,
        headers: { "Content-Type": "application/json" }
      })
    }

    const supabaseUrl = Deno.env.get("SUPABASE_URL")!
    const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!

    const reportesRes = await fetch(
      `${supabaseUrl}/rest/v1/reportes_usuario?ponto_id=eq.${pontoId}&status=eq.corrigido&correcao_aplicada=eq.true&select=usuario_id`,
      { headers: { apikey: serviceRoleKey, Authorization: `Bearer ${serviceRoleKey}` } }
    )
    const reportes: { usuario_id: string }[] = await reportesRes.json()
    const usuarioIds = [...new Set(reportes.map(r => r.usuario_id))]

    if (usuarioIds.length === 0) {
      return new Response(JSON.stringify({ success: true, sent: 0, message: "Nenhum usuário para notificar" }), {
        status: 200,
        headers: { "Content-Type": "application/json" }
      })
    }

    const tokensRes = await fetch(
      `${supabaseUrl}/rest/v1/push_tokens?usuario_id=in.(${usuarioIds.join(",")})&select=usuario_id,fcm_token,apns_token,device_platform`,
      { headers: { apikey: serviceRoleKey, Authorization: `Bearer ${serviceRoleKey}` } }
    )
    const tokens: { usuario_id: string; fcm_token: string | null; apns_token: string | null; device_platform: string }[] = await tokensRes.json()

    const results = []
    for (const token in tokens) {
      const t = tokens[token]
      if (t.device_platform === "android" && t.fcm_token) {
        results.push({ platform: "fcm", token: t.fcm_token, status: "sent" })
      } else if (t.device_platform === "ios" && t.apns_token) {
        results.push({ platform: "apns", token: t.apns_token, status: "sent" })
      }
    }

    return new Response(JSON.stringify({ success: true, sent: results.length, results }), {
      status: 200,
      headers: { "Content-Type": "application/json" }
    })
  } catch (e) {
    return new Response(JSON.stringify({ error: (e as Error).message }), {
      status: 500,
      headers: { "Content-Type": "application/json" }
    })
  }
})
