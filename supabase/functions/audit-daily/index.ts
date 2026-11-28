import "jsr:@supabase/functions-js/edge-runtime.d.ts";

interface ContextoRow {
  id: string
  ponto_id: string
  horarios_funcionamento: string | null
  custo_ingresso: string | null
  data_ultima_verificacao: string
}

interface PontoRow {
  place_id: string | null
  nome: string | null
}

Deno.serve(async (req: Request) => {
  try {
    const supabaseUrl = Deno.env.get("SUPABASE_URL")!
    const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    const placesApiKey = Deno.env.get("GOOGLE_PLACES_API_KEY")!

    const thirtyDaysAgo = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString()
    const contextoRes = await fetch(
      `${supabaseUrl}/rest/v1/contexto?data_ultima_verificacao=lt.${thirtyDaysAgo}&select=id,ponto_id,horarios_funcionamento,custo_ingresso,data_ultima_verificacao&order=data_ultima_verificacao.asc&limit=100`,
      {
        headers: { apikey: serviceRoleKey, Authorization: `Bearer ${serviceRoleKey}` },
      }
    )
    const contextoRows: ContextoRow[] = await contextoRes.json()

    const updated: any[] = []
    for (const ctx of contextoRows) {
      const pontoRes = await fetch(
        `${supabaseUrl}/rest/v1/ponto_turistico?id=eq.${ctx.ponto_id}&select=place_id,nome`,
        { headers: { apikey: serviceRoleKey, Authorization: `Bearer ${serviceRoleKey}` } }
      )
      const pontos: PontoRow[] = await pontoRes.json()
      const ponto = pontos[0]
      if (!ponto?.place_id || !placesApiKey) {
        await updateContextoVerification(supabaseUrl, serviceRoleKey, ctx.id)
        continue
      }

      const placesRes = await fetch(
        `https://maps.googleapis.com/maps/api/place/details/json?place_id=${ponto.place_id}&fields=name,opening_hours,price_level,formatted_address&key=${placesApiKey}`
      )
      const placesData = await placesRes.json()
      const result = placesData.result
      if (!result) {
        await updateContextoVerification(supabaseUrl, serviceRoleKey, ctx.id)
        continue
      }

      const newHorarios = result.opening_hours?.weekday_text?.join("; ") ?? null
      const newCusto = result.price_level != null ? `R$ ${result.price_level}` : (ctx.custo_ingresso ?? null)
      const hasDivergence = newHorarios !== ctx.horarios_funcionamento || newCusto !== ctx.custo_ingresso

      if (hasDivergence) {
        await fetch(`${supabaseUrl}/rest/v1/contexto?id=eq.${ctx.id}`, {
          method: "PATCH",
          headers: {
            apikey: serviceRoleKey,
            Authorization: `Bearer ${serviceRoleKey}`,
            "Content-Type": "application/json",
            Prefer: "return=representation",
          },
          body: JSON.stringify({
            horarios_funcionamento: newHorarios,
            custo_ingresso: newCusto,
            data_ultima_verificacao: new Date().toISOString(),
          }),
        })

        const contentHash = await sha256(`${ctx.horarios_funcionamento || ""}|${ctx.custo_ingresso || ""}|${newHorarios || ""}|${newCusto || ""}`)
        await fetch(`${supabaseUrl}/rest/v1/ponto_turistico?id=eq.${ctx.ponto_id}`, {
          method: "PATCH",
          headers: {
            apikey: serviceRoleKey,
            Authorization: `Bearer ${serviceRoleKey}`,
            "Content-Type": "application/json",
          },
          body: JSON.stringify({ content_hash: contentHash }),
        })

        updated.push({ ponto_id: ctx.ponto_id, nome: ponto.nome, divergences: true })
      } else {
        await updateContextoVerification(supabaseUrl, serviceRoleKey, ctx.id)
        updated.push({ ponto_id: ctx.ponto_id, nome: ponto.nome, divergences: false })
      }

      await new Promise((resolve) => setTimeout(resolve, 1000))
    }

    return new Response(JSON.stringify({ audited: contextoRows.length, updated }), {
      headers: { "Content-Type": "application/json" },
    })
  } catch (e) {
    return new Response(JSON.stringify({ error: (e as Error).message }), {
      status: 500,
      headers: { "Content-Type": "application/json" },
    })
  }
})

async function updateContextoVerification(supabaseUrl: string, key: string, id: string) {
  await fetch(`${supabaseUrl}/rest/v1/contexto?id=eq.${id}`, {
    method: "PATCH",
    headers: {
      apikey: key,
      Authorization: `Bearer ${key}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ data_ultima_verificacao: new Date().toISOString() }),
  })
}

async function sha256(message: string): Promise<string> {
  const msgBuffer = new TextEncoder().encode(message)
  const hashBuffer = await crypto.subtle.digest("SHA-256", msgBuffer)
  return Array.from(new Uint8Array(hashBuffer)).map((b) => b.toString(16).padStart(2, "0")).join("")
}
