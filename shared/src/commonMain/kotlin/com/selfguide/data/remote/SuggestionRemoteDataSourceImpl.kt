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
                setBody(
                    mapOf(
                        "p_usuario_id" to userId,
                        "p_place_id" to placeId,
                        "p_nome" to name,
                        "p_latitude" to latitude,
                        "p_longitude" to longitude
                    )
                )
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
private data class RpcResponse(val status: String, @SerialName("sugestao_id") val suggestionId: String? = null)