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
    distanceMeters: Long = 0,
    language: String? = null
): TouristSpot = TouristSpot(
    id = id,
    name = nome,
    latitude = latitude,
    longitude = longitude,
    triggerRadiusMeters = raio_gatilho_metros.toInt(),
    primaryCategory = null,
    placeId = null,
    contentHash = content_hash,
    status = status_consumo,
    language = language,
    localizedTitle = titulo_local,
    quickScript = roteiro_rapido,
    fullScript = roteiro_completo,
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