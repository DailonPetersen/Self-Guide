export interface Voice {
  name: string
  languageCode: string
  ssmlGender?: string
}

export interface TTSProvider {
  generateAudio(params: {
    text: string
    voice: string
    style: 'rapida' | 'completa'
    language: string
  }): Promise<{ audioBuffer: Buffer; durationSeconds: number }>
  getVoices(language: string): Promise<Voice[]>
  estimateCost(text: string): Promise<{ characters: number; estimatedUSD: number }>
}

export class GoogleTTSProvider implements TTSProvider {
  private readonly apiKey: string
  private readonly endpoint = 'https://texttospeech.googleapis.com/v1/text:synthesize'

  constructor(apiKey: string) {
    this.apiKey = apiKey
  }

  async generateAudio(params: {
    text: string
    voice: string
    style: 'rapida' | 'completa'
    language: string
  }): Promise<{ audioBuffer: Buffer; durationSeconds: number }> {
    const voiceMap: Record<string, string> = {
      'pt-BR': 'pt-BR-Neural2-B',
      'en-US': 'en-US-Neural2-D',
      'es-ES': 'es-ES-Neural2-B',
    }

    const selectedVoice = voiceMap[params.language] ?? params.voice

    const response = await fetch(`${this.endpoint}?key=${this.apiKey}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        input: { text: params.text },
        voice: { languageCode: params.language, name: selectedVoice },
        audioConfig: { audioEncoding: 'MP3', speakingRate: params.style === 'rapida' ? 1.15 : 1.0 },
      }),
    })

    if (!response.ok) {
      const errorText = await response.text()
      throw new Error(`Google TTS failed: ${response.status} ${errorText}`)
    }

    const result = await response.json()
    const audioContent = result.audioContent as string
    const audioBuffer = Uint8Array.from(atob(audioContent), (c) => c.charCodeAt(0))

    return {
      audioBuffer,
      durationSeconds: Math.max(1, Math.round(params.text.length / 15)),
    }
  }

  async getVoices(language: string): Promise<Voice[]> {
    const response = await fetch(`https://texttospeech.googleapis.com/v1/voices?key=${this.apiKey}&languageCode=${language}`)
    if (!response.ok) {
      throw new Error(`Failed to list voices: ${response.status}`)
    }
    const data = await response.json()
    return (data.voices ?? []).map((v: any) => ({
      name: v.name,
      languageCode: v.languageCodes?.[0] ?? language,
      ssmlGender: v.ssmlGender,
    }))
  }

  async estimateCost(text: string): Promise<{ characters: number; estimatedUSD: number }> {
    const characters = text.length
    const ratePerMillion = 4.0
    const estimatedUSD = Number(((characters / 1_000_000) * ratePerMillion).toFixed(4))
    return { characters, estimatedUSD }
  }
}

export class TTSProviderFactory {
  static create(provider?: string): TTSProvider {
    const selected = provider ?? Deno.env.get('TTS_PROVIDER') ?? 'google'
    if (selected === 'google') {
      const apiKey = Deno.env.get('GOOGLE_TTS_API_KEY')
      if (!apiKey) {
        throw new Error('GOOGLE_TTS_API_KEY is required for Google TTS provider')
      }
      return new GoogleTTSProvider(apiKey)
    }
    throw new Error(`Unsupported TTS provider: ${selected}`)
  }
}
