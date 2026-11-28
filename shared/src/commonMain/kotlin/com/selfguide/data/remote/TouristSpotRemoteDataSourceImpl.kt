package com.selfguide.data.remote

import com.selfguide.data.model.TouristSpotDto
import com.selfguide.network.SupabaseConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class TouristSpotRemoteDataSourceImpl(
    private val client: HttpClient,
    private val supabaseConfig: SupabaseConfig
) : TouristSpotRemoteDataSource {

    override suspend fun fetchNearbyPoints(
        userId: String,
        latitude: Double,
        longitude: Double,
        language: String
    ): List<TouristSpotDto> {
        val response = client.post("${supabaseConfig.supabaseUrl}/functions/v1/buscar-pontos-proximos") {
            headers {
                append(HttpHeaders.ContentType, "application/json")
                append(HttpHeaders.Authorization, "Bearer ${supabaseConfig.supabaseAnonKey}")
            }
            setBody(
                mapOf(
                    "usuario_id" to userId,
                    "latitude" to latitude,
                    "longitude" to longitude,
                    "idioma" to language
                )
            )
            contentType(ContentType.Application.Json)
        }
        return response.body<List<TouristSpotDto>>()
    }

    override suspend fun fetchPointById(id: String, language: String): TouristSpotDto? = null

    override suspend fun pushConsumption(userId: String, pointId: String) {
        client.post("${supabaseConfig.supabaseUrl}/rest/v1/historico_usuario") {
            headers {
                append(HttpHeaders.ContentType, "application/json")
                append(HttpHeaders.Authorization, "Bearer ${supabaseConfig.supabaseAnonKey}")
                append("apikey", supabaseConfig.supabaseAnonKey)
                append("Prefer", "resolution=merge-duplicates,return=minimal")
            }
            setBody(
                listOf(
                    mapOf(
                        "usuario_id" to userId,
                        "ponto_id" to pointId,
                        "status_consumo" to "consumido",
                        "pendente_sync" to false
                    )
                )
            )
        }
    }

    override suspend fun verifyContentHash(userId: String, points: List<Pair<String, String>>): List<String> {
        if (points.isEmpty()) return emptyList()

        val payload = points.map { (id, hash) -> mapOf("id" to id, "hash" to hash) }

        val response = client.post("${supabaseConfig.supabaseUrl}/functions/v1/verificar-content-hash") {
            headers {
                append(HttpHeaders.ContentType, "application/json")
                append(HttpHeaders.Authorization, "Bearer ${supabaseConfig.supabaseAnonKey}")
                append("apikey", supabaseConfig.supabaseAnonKey)
            }
            setBody(
                mapOf(
                    "usuario_id" to userId,
                    "pontos" to payload
                )
            )
            contentType(ContentType.Application.Json)
        }
        return response.body<List<String>>()
    }
}