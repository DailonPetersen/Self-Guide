package com.selfguide.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TouristSpotDto(
    val id: String,
    @SerialName("nome") val name: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("raio_gatilho_metros") val triggerRadiusMeters: Int,
    @SerialName("categoria_principal") val primaryCategory: String?,
    @SerialName("place_id") val placeId: String?,
    @SerialName("content_hash") val contentHash: String?,
    val status: String,
    @SerialName("idioma") val language: String?,
    @SerialName("titulo_local") val localizedTitle: String?,
    @SerialName("roteiro_rapido") val quickScript: String?,
    @SerialName("roteiro_completo") val fullScript: String?,
    @SerialName("audio_url_rapido") val quickAudioUrl: String?,
    @SerialName("audio_url_completo") val fullAudioUrl: String?,
    @SerialName("imagem_url") val imageUrl: String?,
    @SerialName("horarios_funcionamento") val openingHours: String?,
    @SerialName("custo_ingresso") val ticketCost: String?,
    @SerialName("categorias") val categories: List<String>,
    @SerialName("fonte_url") val sourceUrl: String?,
    @SerialName("distancia_metros") val distanceMeters: Long,
    val rank: Long,
    @SerialName("is_premium") val isPremium: Boolean,
    @SerialName("is_ativo") val isActive: Boolean
)