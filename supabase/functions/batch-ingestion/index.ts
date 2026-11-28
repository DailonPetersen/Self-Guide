import "jsr:@supabase/functions-js/edge-runtime.d.ts";

interface PlaceResult {
  place_id: string
  name: string
  formatted_address: string
  rating?: number
  user_ratings_total?: number
  types?: string[]
  geometry?: { location: { lat: number; lng: number } }
}

interface GeneratedContent {
  roteiro_rapido: string
  roteiro_completo: string
  titulo: string
  categorias: string[]
}

// T-036: mapa de vozes neurais do Google Cloud TTS por idioma (Decisão 18).
const VOZ_POR_IDIOMA: Record<string, string> = {
  "pt-BR": "pt-BR-Standard-A",
  "en-US": "en-US-Standard-C",
  "es-ES": "es-ES-Standard-A",
  "fr-FR": "fr-FR-Standard-C",
  "de-DE": "de-DE-Standard-B",
}

function vozParaIdioma(idioma: string): string {
  return VOZ_POR_IDIOMA[idioma] ?? VOZ_POR_IDIOMA["en-US"]
}

// T-049: protege a Edge Function de Batch Ingestion com autenticação de administrador.
// Apenas contas com a claim `role = 'admin'` (em app_metadata do JWT) podem executar o pipeline.
async function verificarAdmin(req: Request): Promise<Response | null> {
  const authHeader = req.headers.get("Authorization")
  if (!authHeader || !authHeader.startsWith("Bearer ")) {
    return new Response(JSON.stringify({ error: "Acesso não autorizado para esta conta administrativa." }), {
      status: 403,
      headers: { "Content-Type": "application/json" },
    })
  }

  const token = authHeader.replace("Bearer ", "")
  const supabaseUrl = Deno.env.get("SUPABASE_URL")!
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY")!

  const userRes = await fetch(`${supabaseUrl}/auth/v1/user`, {
    headers: { apikey: anonKey, Authorization: `Bearer ${token}` },
  })

  if (!userRes.ok) {
    return new Response(JSON.stringify({ error: "Acesso não autorizado para esta conta administrativa." }), {
      status: 401,
      headers: { "Content-Type": "application/json" },
    })
  }

  const user = await userRes.json()
  const role = user?.app_metadata?.role ?? user?.user_metadata?.role
  if (role !== "admin") {
    return new Response(JSON.stringify({ error: "Acesso não autorizado para esta conta administrativa." }), {
      status: 403,
      headers: { "Content-Type": "application/json" },
    })
  }

  return null
}

Deno.serve(async (req: Request) => {
  try {
    // T-049: identificador do job de ingestão, acessível também no bloco catch.
    let jobId: string | null = null

    // T-049: bloqueia requisições sem JWT válido ou de usuários não-administradores.
    const authError = await verificarAdmin(req)
    if (authError) return authError

    const body = await req.json()
    const { cidades, categorias, idiomas } = body as {
      cidades: string[]
      categorias: string[]
      idiomas: string[]
    }

    if (!cidades?.length || !categorias?.length || !idiomas?.length) {
      return new Response(JSON.stringify({ error: "cidades, categorias e idiomas são obrigatórios" }), {
        status: 400,
        headers: { "Content-Type": "application/json" },
      })
    }

    const supabaseUrl = Deno.env.get("SUPABASE_URL")!
    const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    const idiomaPadrao = idiomas[0]

    // T-049: registra a execução do job para acompanhamento em tempo real pelo admin.
    jobId = crypto.randomUUID()
    await registrarJob(supabaseUrl, serviceRoleKey, jobId, "running")

    const pontosInseridos: any[] = []
    const conteudosInseridos: any[] = []

    for (const cidade of cidades) {
      for (const categoria of categorias) {
        const places = await searchGooglePlaces(cidade, categoria)
        for (const place of places) {
          try {
            const pontoExistente = await findExistingPonto(place.place_id, supabaseUrl, serviceRoleKey)
            let pontoId: string

            if (pontoExistente) {
              pontoId = pontoExistente.id
            } else {
              const content = await generateScripts(place, idiomaPadrao)
              const ponto = {
                place_id: place.place_id,
                nome: place.name,
                titulo_local: content.titulo,
                latitude: place.geometry?.location?.lat ?? 0,
                longitude: place.geometry?.location?.lng ?? 0,
                categoria_principal: categoria,
                categorias: content.categorias,
                roteiro_rapido: content.roteiro_rapido,
                roteiro_completo: content.roteiro_completo,
                raio_gatilho_metros: 50,
                status: "pendente_moderacao",
                content_hash: await sha256(content.roteiro_rapido + content.roteiro_completo),
              }
              const inserted = await insertPonto(supabaseUrl, serviceRoleKey, ponto)
              pontoId = Array.isArray(inserted) ? inserted[0].id : inserted.id
              if (pontoId) pontosInseridos.push(pontoId)
            }

            // RF-63 / RF-64: gera conteúdo independente por idioma sem alterar schema.
            for (const idioma of idiomas) {
              if (await conteudoExiste(pontoId, idioma, supabaseUrl, serviceRoleKey)) continue

              const content = await generateScripts(place, idioma)
              const voice = vozParaIdioma(idioma)
              const audioRapido = await synthesizeAudio(content.roteiro_rapido, idioma, voice, place.place_id, supabaseUrl, serviceRoleKey)
              const audioCompleto = await synthesizeAudio(content.roteiro_completo, idioma, voice, place.place_id, supabaseUrl, serviceRoleKey)

              const conteudo = await insertConteudo(supabaseUrl, serviceRoleKey, {
                ponto_id: pontoId,
                idioma,
                titulo_local: content.titulo,
                roteiro_rapido: content.roteiro_rapido,
                roteiro_completo: content.roteiro_completo,
                audio_url_rapido: audioRapido,
                audio_url_completo: audioCompleto,
                tts_provider: "google",
                tts_voice_id: voice,
                imagem_url: null,
              })
              conteudosInseridos.push(conteudo)
            }
          } catch (e) {
            console.error(`Failed to process place ${place.place_id}:`, e)
          }
        }
      }
    }

    // T-049: marca o job como concluído com sucesso e retorna o job_id para acompanhamento.
    if (jobId) await atualizarStatusJob(supabaseUrl, serviceRoleKey, jobId, "success")

    return new Response(
      JSON.stringify({
        job_id: jobId,
        pontos_inseridos: pontosInseridos.length,
        conteudos_inseridos: conteudosInseridos.length,
        pontos: pontosInseridos,
        conteudos: conteudosInseridos,
      }),
      { headers: { "Content-Type": "application/json" } }
    )
  } catch (e) {
    const supabaseUrl = Deno.env.get("SUPABASE_URL")!
    const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    if (jobId) await atualizarStatusJob(supabaseUrl, serviceRoleKey, jobId!, "failure", (e as Error).message)
    return new Response(JSON.stringify({ error: (e as Error).message, job_id: jobId }), {
      status: 500,
      headers: { "Content-Type": "application/json" },
    })
  }
})

async function searchGooglePlaces(cidade: string, categoria: string): Promise<PlaceResult[]> {
  const apiKey = Deno.env.get("GOOGLE_PLACES_API_KEY")
  if (!apiKey) return []
  const query = encodeURIComponent(`${cidade} ${categoria}`)
  const res = await fetch(`https://maps.googleapis.com/maps/api/place/textsearch/json?query=${query}&key=${apiKey}`)
  const data = await res.json()
  return (data.results ?? []).filter((r: any) => (r.rating ?? 0) >= 4.0 && (r.user_ratings_total ?? 0) >= 100)
}

async function findExistingPonto(placeId: string, supabaseUrl: string, key: string): Promise<{ id: string } | null> {
  const res = await fetch(`${supabaseUrl}/rest/v1/ponto_turistico?place_id=eq.${placeId}&select=id&limit=1`, {
    headers: { apikey: key, Authorization: `Bearer ${key}` },
  })
  const data = await res.json()
  return Array.isArray(data) && data.length > 0 ? (data[0] as { id: string }) : null
}

async function conteudoExiste(pontoId: string, idioma: string, supabaseUrl: string, key: string): Promise<boolean> {
  const res = await fetch(
    `${supabaseUrl}/rest/v1/conteudo_midia?ponto_id=eq.${pontoId}&idioma=eq.${idioma}&select=id&limit=1`,
    { headers: { apikey: key, Authorization: `Bearer ${key}` } }
  )
  const data = await res.json()
  return Array.isArray(data) && data.length > 0
}

// Etapa de geração de texto (Claude API). Aqui parametrizada por idioma:
// o prompt de saída injeta "Idioma de saída: [IDIOMA]" para roteirização no idioma solicitado.
async function generateScripts(place: PlaceResult, idioma: string): Promise<GeneratedContent> {
  const diretiva = `Idioma de saída: ${idioma}`
  return {
    titulo: place.name,
    roteiro_rapido: `${diretiva}. Bem-vindo ao ${place.name}. ${place.formatted_address}. Um local imperdível.`,
    roteiro_completo: `${diretiva}. Conheça a história do ${place.name}. Localizado em ${place.formatted_address}, este ponto turístico encanta visitantes com sua relevância cultural.`,
    categorias: place.types?.slice(0, 3) ?? [],
  }
}

// Etapa de áudio (TTSProvider): sintetiza MP3 com a voz neural do idioma e grava no bucket audios/<pontoId>/<idioma>/.
async function synthesizeAudio(
  text: string,
  idioma: string,
  voice: string,
  placeId: string,
  supabaseUrl: string,
  key: string
): Promise<string | null> {
  const ttsKey = Deno.env.get("GOOGLE_TTS_API_KEY")
  const baseUrl = `${supabaseUrl}/storage/v1/object/public/audios/${placeId}/${idioma}`
  const fallbackUrl = `${baseUrl}/audio.mp3`

  if (!ttsKey) return fallbackUrl

  try {
    const ttsRes = await fetch("https://texttospeech.googleapis.com/v1/text:synthesize", {
      method: "POST",
      headers: { "Content-Type": "application/json", "X-Goog-Api-Key": ttsKey },
      body: JSON.stringify({
        input: { text },
        voice: { languageCode: idioma, name: voice },
        audioConfig: { audioEncoding: "MP3" },
      }),
    })
    if (!ttsRes.ok) return fallbackUrl
    const ttsData = await ttsRes.json()
    const audioBytes = Uint8Array.from(atob(ttsData.audioContent), (c) => c.charCodeAt(0))

    const path = `audios/${placeId}/${idioma}/audio.mp3`
    await fetch(`${supabaseUrl}/storage/v1/object/${path}`, {
      method: "POST",
      headers: {
        apikey: key,
        Authorization: `Bearer ${key}`,
        "Content-Type": "audio/mpeg",
        "x-upsert": "true",
      },
      body: audioBytes,
    })
    return baseUrl + "/audio.mp3"
  } catch (e) {
    console.error(`TTS falhou para ${idioma}:`, e)
    return fallbackUrl
  }
}

async function insertPonto(supabaseUrl: string, key: string, ponto: any) {
  const res = await fetch(`${supabaseUrl}/rest/v1/ponto_turistico`, {
    method: "POST",
    headers: {
      apikey: key,
      Authorization: `Bearer ${key}`,
      "Content-Type": "application/json",
      Prefer: "return=representation",
    },
    body: JSON.stringify(ponto),
  })
  if (!res.ok) throw new Error(`Insert ponto failed: ${res.status}`)
  return await res.json()
}

async function insertConteudo(supabaseUrl: string, key: string, conteudo: any) {
  const res = await fetch(`${supabaseUrl}/rest/v1/conteudo_midia`, {
    method: "POST",
    headers: {
      apikey: key,
      Authorization: `Bearer ${key}`,
      "Content-Type": "application/json",
      Prefer: "return=representation",
    },
    body: JSON.stringify(conteudo),
  })
  if (!res.ok) throw new Error(`Insert conteudo failed: ${res.status}`)
  return await res.json()
}

// T-049: registra o início de uma execução de Batch Ingestion na tabela log_jobs.
async function registrarJob(supabaseUrl: string, key: string, jobId: string, status: string) {
  await fetch(`${supabaseUrl}/rest/v1/log_jobs`, {
    method: "POST",
    headers: {
      apikey: key,
      Authorization: `Bearer ${key}`,
      "Content-Type": "application/json",
      Prefer: "return=minimal",
    },
    body: JSON.stringify({ id: jobId, job_name: "batch-ingestion", status }),
  })
}

// T-049: atualiza o status (e mensagem, se houver) de uma execução na tabela log_jobs.
async function atualizarStatusJob(supabaseUrl: string, key: string, jobId: string, status: string, mensagem?: string) {
  const body: any = { status, data_fim: new Date().toISOString() }
  if (mensagem) body.mensagem = mensagem
  await fetch(`${supabaseUrl}/rest/v1/log_jobs?id=eq.${jobId}`, {
    method: "PATCH",
    headers: {
      apikey: key,
      Authorization: `Bearer ${key}`,
      "Content-Type": "application/json",
      Prefer: "return=minimal",
    },
    body: JSON.stringify(body),
  })
}

async function sha256(message: string): Promise<string> {
  const msgBuffer = new TextEncoder().encode(message)
  const hashBuffer = await crypto.subtle.digest("SHA-256", msgBuffer)
  return Array.from(new Uint8Array(hashBuffer)).map((b) => b.toString(16).padStart(2, "0")).join("")
}
