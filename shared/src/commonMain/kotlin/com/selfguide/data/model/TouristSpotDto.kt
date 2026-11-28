package com.selfguide.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TouristSpotDto(
    val id: String,
    @SerialName("nome") val name: String,
    val latitude: Double,
    val longitude: Double,
    @SerialName("raioGatilhoMetros") val triggerRadiusMeters: Int,
    @SerialName("categoriaPrincipal") val primaryCategory: String?,
    val placeId: String?,
    val contentHash: String?,
    val status: String,
    @SerialName("idioma") val language: String?,
    @SerialName("tituloLocal") val localizedTitle: String?,
    @SerialName("roteiroRapido") val quickScript: String?,
    @SerialName("roteiroCompleto") val fullScript: String?,
    @SerialName("audioUrlRapido") val quickAudioUrl: String?,
    @SerialName("audioUrlCompleto") val fullAudioUrl: String?,
    @SerialName("imagemUrl") val imageUrl: String?,
    @SerialName("horariosFuncionamento") val openingHours: String?,
    @SerialName("custoIngresso") val ticketCost: String?,
    val categories: List<String>,
    @SerialName("fonteUrl") val sourceUrl: String?,
    @SerialName("distanciaMetros") val distanceMeters: Long,
    val rank: Long,
    val isPremium: Boolean,
    @SerialName("isAtivo") val isActive: Boolean
)