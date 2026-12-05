package com.selfguide.data.remote

import com.selfguide.domain.repository.SuggestionResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class SuggestionRemoteDataSourceImpl(
    private val client: HttpClient,
    private val supabaseConfig: SupabaseConfig
) : SuggestionRemoteDataSource {

    override suspend fun sendSuggestion(
        accessToken: String,
        userId: String,
        placeId: String,
        name: String,
        latitude: Double,
        longitude: Double
    ): SuggestionResult {
        return try {
            val response = client.post("${supabaseConfig.supabaseUrl}/rest/v1/rpc/enviar_sugestao_lugar") {
                headers {
                    append(HttpHeaders.ContentType, "application/json")
                    append(HttpHeaders.Authorization, "Bearer $accessToken")
                    append("apikey", supabaseConfig.supabaseAnonKey)
                }
                contentType(ContentType.Application.Json)
                setBody(SuggestionRequest(userId, placeId, name, latitude, longitude))
            }.body<RpcResponse>()

            when (response.status) {
                "ja_no_guia" -> SuggestionResult.ALREADY_IN_GUIDE
                "criado" -> SuggestionResult.CREATED
                "votou" -> SuggestionResult.VOTED
                "ja_votou" -> SuggestionResult.ALREADY_VOTED
                else -> SuggestionResult.ERROR
            }
        } catch (e: Exception) {
            SuggestionResult.ERROR
        }
    }
}

@Serializable
private data class SuggestionRequest(
    @SerialName("p_usuario_id") val userId: String,
    @SerialName("p_place_id") val placeId: String,
    @SerialName("p_nome") val name: String,
    @SerialName("p_latitude") val latitude: Double,
    @SerialName("p_longitude") val longitude: Double
)

@Serializable
private data class RpcResponse(val status: String, @SerialName("sugestao_id") val suggestionId: String? = null)