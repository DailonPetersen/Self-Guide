package com.selfguide.data.mapper

import com.selfguide.data.model.TouristSpotDto
import com.selfguide.database.PontoLocal
import com.selfguide.domain.model.TouristSpot

fun TouristSpotDto.toDomain(): TouristSpot = TouristSpot(
    id = id,
    name = name,
    latitude = latitude,
    longitude = longitude,
    triggerRadiusMeters = triggerRadiusMeters,
    primaryCategory = primaryCategory,
    placeId = placeId,
    contentHash = contentHash,
    status = status,
    language = language,
    localizedTitle = localizedTitle,
    quickScript = quickScript,
    fullScript = fullScript,
    quickAudioUrl = quickAudioUrl,
    fullAudioUrl = fullAudioUrl,
    imageUrl = imageUrl,
    openingHours = openingHours,
    ticketCost = ticketCost,
    categories = categories,
    sourceUrl = sourceUrl,
    distanceMeters = distanceMeters,
    rank = rank,
    isPremium = isPremium,
    isActive = isActive
)

fun PontoLocal.toDomain(
    distanceMeters: Long? = null,
    language: String? = null
): TouristSpot = TouristSpot(
    id = id,
    name = nome,
    latitude = latitude,
    longitude = longitude,
    triggerRadiusMeters = raio_gatilho_metros.toInt(),
    primaryCategory = categoria_principal,
    placeId = null,
    contentHash = content_hash,
    status = status_consumo,
    language = language,
    localizedTitle = titulo_local,
    quickScript = roteiro_rapido.ifEmpty { null },
    fullScript = roteiro_completo.ifEmpty { null },
    quickAudioUrl = audio_url_rapido,
    fullAudioUrl = audio_url_completo,
    imageUrl = imagem_url,
    openingHours = horarios_funcionamento,
    ticketCost = custo_ingresso,
    categories = emptyList(),
    sourceUrl = null,
    distanceMeters = distanceMeters,
    rank = rank,
    isPremium = is_premium.toInt() != 0,
    isActive = is_ativo.toInt() != 0
)

/**
 * Cache row for a point received from the backend. [previous] is the row already
 * cached for the same point; each downloaded audio flag survives only while neither
 * the content hash nor the URL of that version changes.
 */
fun TouristSpot.toEntity(previous: PontoLocal?, cachedAt: String): PontoLocal {
    val hash = contentHash.orEmpty()
    val unchanged = previous?.takeIf { it.content_hash == hash }
    return PontoLocal(
        id = id,
        nome = name,
        latitude = latitude,
        longitude = longitude,
        raio_gatilho_metros = triggerRadiusMeters.toLong(),
        titulo_local = localizedTitle ?: name,
        roteiro_rapido = quickScript.orEmpty(),
        roteiro_completo = fullScript.orEmpty(),
        audio_url_rapido = quickAudioUrl,
        audio_url_completo = fullAudioUrl,
        imagem_url = imageUrl,
        horarios_funcionamento = openingHours,
        custo_ingresso = ticketCost,
        content_hash = hash,
        rank = rank,
        is_premium = if (isPremium) 1L else 0L,
        is_ativo = if (isActive) 1L else 0L,
        status_consumo = "nao_visto",
        pendente_sync = 0L,
        audio_rapido_cached = unchanged?.takeIf { it.audio_url_rapido == quickAudioUrl }?.audio_rapido_cached ?: 0L,
        audio_completo_cached = unchanged?.takeIf { it.audio_url_completo == fullAudioUrl }?.audio_completo_cached ?: 0L,
        data_cache = cachedAt,
        categoria_principal = primaryCategory
    )
}
