import "jsr:@supabase/functions-js/edge-runtime.d.ts";

interface ControleErro {
  id: string
  ponto_id: string
  contador_alertas: number
}

interface Reporte {
  id: string
  usuario_id: string
  ponto_id: string
  categoria: string
  descricao_livre: string
  status: string
  correcao_aplicada: boolean
}

Deno.serve(async (req: Request) => {
  try {
    const supabaseUrl = Deno.env.get("SUPABASE_URL")!
    const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    const placesApiKey = Deno.env.get("GOOGLE_PLACES_API_KEY")!

    const { pontoId } = await req.json().catch(() => ({ pontoId: null }))
    if (!pontoId) {
      return new Response(JSON.stringify({ error: "pontoId é obrigatório" }), {
        status: 400,
        headers: { "Content-Type": "application/json" },
      })
    }

    const controleRes = await fetch(
      `${supabaseUrl}/rest/v1/controle_erros?ponto_id=eq.${pontoId}&select=*`,
      { headers: { apikey: serviceRoleKey, Authorization: `Bearer ${serviceRoleKey}` } }
    )
    const controles: ControleErro[] = await controleRes.json()
    const controle = controles[0]
    if (!controle) {
      return new Response(JSON.stringify({ error: "Controle de erros não encontrado" }), {
        status: 404,
        headers: { "Content-Type": "application/json" },
      })
    }

    const pontoRes = await fetch(
      `${supabaseUrl}/rest/v1/ponto_turistico?id=eq.${pontoId}&select=place_id,nome,titulo_local`,
      { headers: { apikey: serviceRoleKey, Authorization: `Bearer ${serviceRoleKey}` } }
    )
    const pontos: any[] = await pontoRes.json()
    const ponto = pontos[0]
    if (!ponto?.place_id || !placesApiKey) {
      await resetAlerts(supabaseUrl, serviceRoleKey, pontoId, controle.id)
      return new Response(JSON.stringify({ status: "skipped", reason: "missing_place_id_or_api_key" }), {
        headers: { "Content-Type": "application/json" },
      })
    }

    const placesRes = await fetch(
      `https://maps.googleapis.com/maps/api/place/details/json?place_id=${ponto.place_id}&fields=name,opening_hours,price_level,formatted_address&key=${placesApiKey}`
    )
    const placesData = await placesRes.json()
    const result = placesData.result
    if (!result) {
      await markReportsNoDivergence(supabaseUrl, serviceRoleKey, pontoId)
      await resetAlerts(supabaseUrl, serviceRoleKey, pontoId, controle.id)
      return new Response(JSON.stringify({ status: "no_data" }), {
        headers: { "Content-Type": "application/json" },
      })
    }

    const contextoRes = await fetch(
      `${supabaseUrl}/rest/v1/contexto?ponto_id=eq.${pontoId}&select=horarios_funcionamento,custo_ingresso`,
      { headers: { apikey: serviceRoleKey, Authorization: `Bearer ${serviceRoleKey}` } }
    )
    const contextoRows: any[] = await contextoRes.json()
    const ctx = contextoRows[0]

    const newHorarios = result.opening_hours?.weekday_text?.join("; ") ?? null
    const newCusto = result.price_level != null ? `R$ ${result.price_level}` : (ctx?.custo_ingresso ?? null)
    const hasDivergence = newHorarios !== ctx?.horarios_funcionamento || newCusto !== ctx?.custo_ingresso

    if (hasDivergence) {
      if (ctx?.id) {
        await fetch(`${supabaseUrl}/rest/v1/contexto?id=eq.${ctx.id}`, {
          method: "PATCH",
          headers: {
            apikey: serviceRoleKey,
            Authorization: `Bearer ${serviceRoleKey}`,
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            horarios_funcionamento: newHorarios,
            custo_ingresso: newCusto,
          }),
        })
      }

      const contentHash = await sha256(`${ctx?.horarios_funcionamento || ""}|${ctx?.custo_ingresso || ""}|${newHorarios || ""}|${newCusto || ""}`)
      await fetch(`${supabaseUrl}/rest/v1/ponto_turistico?id=eq.${pontoId}`, {
        method: "PATCH",
        headers: {
          apikey: serviceRoleKey,
          Authorization: `Bearer ${serviceRoleKey}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ content_hash: contentHash }),
      })

      await fetch(`${supabaseUrl}/rest/v1/reportes_usuario?ponto_id=eq.${pontoId}`, {
        method: "PATCH",
        headers: {
          apikey: serviceRoleKey,
          Authorization: `Bearer ${serviceRoleKey}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ status: "corrigido", correcao_aplicada: true }),
      })

      await fetch(`${supabaseUrl}/rest/v1/controle_erros?id=eq.${controle.id}`, {
        method: "PATCH",
        headers: {
          apikey: serviceRoleKey,
          Authorization: `Bearer ${serviceRoleKey}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ contador_alertas: 0 }),
      })

      await sendPushNotification(supabaseUrl, serviceRoleKey, pontoId, ponto.nome)

      return new Response(JSON.stringify({ status: "corrected", pontoId }), {
        headers: { "Content-Type": "application/json" },
      })
    } else {
      await markReportsNoDivergence(supabaseUrl, serviceRoleKey, pontoId)
      await resetAlerts(supabaseUrl, serviceRoleKey, pontoId, controle.id)
      return new Response(JSON.stringify({ status: "no_divergence", pontoId }), {
        headers: { "Content-Type": "application/json" },
      })
    }
  } catch (e) {
    return new Response(JSON.stringify({ error: (e as Error).message }), {
      status: 500,
      headers: { "Content-Type": "application/json" },
    })
  }
})

async function resetAlerts(supabaseUrl: string, key: string, pontoId: string, controleId: string) {
  await fetch(`${supabaseUrl}/rest/v1/controle_erros?id=eq.${controleId}`, {
    method: "PATCH",
    headers: { apikey: key, Authorization: `Bearer ${key}`, "Content-Type": "application/json" },
    body: JSON.stringify({ contador_alertas: 0 }),
  })
}

async function markReportsNoDivergence(supabaseUrl: string, key: string, pontoId: string) {
  await fetch(`${supabaseUrl}/rest/v1/reportes_usuario?ponto_id=eq.${pontoId}&status=eq.pendente`, {
    method: "PATCH",
    headers: { apikey: key, Authorization: `Bearer ${key}`, "Content-Type": "application/json" },
    body: JSON.stringify({ status: "sem_divergencia" }),
  })
}

async function sendPushNotification(supabaseUrl: string, key: string, pontoId: string, nome: string) {
  await fetch(`${supabaseUrl}/functions/v1/fcm-notifications`, {
    method: "POST",
    headers: { apikey: key, Authorization: `Bearer ${key}`, "Content-Type": "application/json" },
    body: JSON.stringify({
      ponto_id: pontoId,
      titulo: "Obrigado!",
      mensagem: `As informações do local ${nome ?? ""} foram atualizadas graças à sua colaboração.`,
    }),
  })
}

async function sha256(message: string): Promise<string> {
  const msgBuffer = new TextEncoder().encode(message)
  const hashBuffer = await crypto.subtle.digest("SHA-256", msgBuffer)
  return Array.from(new Uint8Array(hashBuffer)).map((b) => b.toString(16).padStart(2, "0")).join("")
}
