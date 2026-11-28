import "jsr:@supabase/functions-js/edge-runtime.d.ts";

interface Sugestao {
  id: string
  place_id: string
  nome_sugerido: string
  contador_votos: number
  status: string
}

Deno.serve(async (req: Request) => {
  try {
    const supabaseUrl = Deno.env.get("SUPABASE_URL")!
    const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    const anthropicKey = Deno.env.get("ANTHROPIC_API_KEY")
    const placesApiKey = Deno.env.get("GOOGLE_PLACES_API_KEY")

    const res = await fetch(`${supabaseUrl}/rest/v1/sugestoes_usuario?status=in.(aguardando_votos,em_moderacao)&contador_votos=gte.10&select=*`, {
      headers: { apikey: serviceRoleKey, Authorization: `Bearer ${serviceRoleKey}` },
    })
    const sugestoes: Sugestao[] = await res.json()

    const processed: any[] = []
    for (const sugestao of sugestoes) {
      try {
        const placesRes = await fetch(
          `https://maps.googleapis.com/maps/api/place/details/json?place_id=${sugestao.place_id}&fields=name,rating,user_ratings_total,types,formatted_address&key=${placesApiKey}`
        )
        const placesData = await placesRes.json()
        const result = placesData.result
        if (!result) {
          await updateSugestao(supabaseUrl, serviceRoleKey, sugestao.id, "rejeitado", "Local não encontrado no Google Places")
          processed.push({ id: sugestao.id, status: "rejeitado", motivo: "not_found" })
          continue
        }

        const exists = await checkExistingPlace(sugestao.place_id, supabaseUrl, serviceRoleKey)
        if (exists) {
          await updateSugestao(supabaseUrl, serviceRoleKey, sugestao.id, "rejeitado", "duplicata")
          processed.push({ id: sugestao.id, status: "rejeitado", motivo: "duplicate" })
          continue
        }

        if (!anthropicKey) {
          await updateSugestao(supabaseUrl, serviceRoleKey, sugestao.id, "aprovado")
          processed.push({ id: sugestao.id, status: "aprovado" })
          continue
        }

        const evaluation = await evaluateWithClaude(anthropicKey, result)
        if (evaluation.aprovado) {
          await insertPontoTuristico(supabaseUrl, serviceRoleKey, sugestao, result)
          await updateSugestao(supabaseUrl, serviceRoleKey, sugestao.id, "aprovado")
          processed.push({ id: sugestao.id, status: "aprovado" })
        } else {
          await updateSugestao(supabaseUrl, serviceRoleKey, sugestao.id, "rejeitado", evaluation.motivo)
          processed.push({ id: sugestao.id, status: "rejeitado", motivo: evaluation.motivo })
        }
      } catch (e) {
        console.error(`Failed to moderate suggestion ${sugestao.id}:`, e)
      }
    }

    return new Response(JSON.stringify({ processed: processed.length, results: processed }), {
      headers: { "Content-Type": "application/json" },
    })
  } catch (e) {
    return new Response(JSON.stringify({ error: (e as Error).message }), {
      status: 500,
      headers: { "Content-Type": "application/json" },
    })
  }
})

async function checkExistingPlace(placeId: string, supabaseUrl: string, key: string): Promise<boolean> {
  const res = await fetch(`${supabaseUrl}/rest/v1/ponto_turistico?place_id=eq.${placeId}&select=id`, {
    headers: { apikey: key, Authorization: `Bearer ${key}` },
  })
  const data = await res.json()
  return Array.isArray(data) && data.length > 0
}

async function evaluateWithClaude(apiKey: string, place: any): Promise<{ aprovado: boolean; motivo: string }> {
  try {
    const res = await fetch("https://api.anthropic.com/v1/messages", {
      method: "POST",
      headers: {
        "x-api-key": apiKey,
        "anthropic-version": "2023-06-01",
        "content-type": "application/json",
      },
      body: JSON.stringify({
        model: "claude-sonnet-4-20250514",
        max_tokens: 256,
        messages: [
          {
            role: "user",
            content: `Avalie se o local "${place.name}" (${place.formatted_address}) é um atrativo turístico relevante.\nCategorias: ${place.types?.join(", ") ?? "N/A"}\nRating: ${place.rating ?? "N/A"} (${place.user_ratings_total ?? 0} reviews)\nResponda estritamente em JSON: { "aprovado": boolean, "motivo": string }`,
          },
        ],
      }),
    })
    const data = await res.json()
    const text = data.content?.[0]?.text ?? "{}"
    const jsonMatch = text.match(/\{[\s\S]*\}/)
    if (jsonMatch) {
      return JSON.parse(jsonMatch[0])
    }
  } catch (e) {
    console.error("Claude evaluation failed:", e)
  }
  return { aprovado: false, motivo: "Erro na avaliação da IA" }
}

async function insertPontoTuristico(supabaseUrl: string, key: string, sugestao: Sugestao, place: any) {
  const ponto = {
    nome: sugestao.nome_sugerido,
    place_id: sugestao.place_id,
    latitude: place.geometry?.location?.lat ?? 0,
    longitude: place.geometry?.location?.lng ?? 0,
    categoria_principal: place.types?.[0] ?? "geral",
    categorias: place.types?.slice(0, 5) ?? [],
    status: "pendente_moderacao",
    content_hash: crypto.randomUUID(),
  }
  await fetch(`${supabaseUrl}/rest/v1/ponto_turistico`, {
    method: "POST",
    headers: {
      apikey: key,
      Authorization: `Bearer ${key}`,
      "Content-Type": "application/json",
      Prefer: "return=representation",
    },
    body: JSON.stringify(ponto),
  })
}

async function updateSugestao(supabaseUrl: string, key: string, id: string, status: string, motivo?: string) {
  const body: any = { status, data_atualizacao: new Date().toISOString() }
  if (motivo) body.motivo_rejeicao = motivo
  await fetch(`${supabaseUrl}/rest/v1/sugestoes_usuario?id=eq.${id}`, {
    method: "PATCH",
    headers: { apikey: key, Authorization: `Bearer ${key}`, "Content-Type": "application/json" },
    body: JSON.stringify(body),
  })
}
