package com.selfguide.data.remote

import com.selfguide.domain.model.Badge
import com.selfguide.domain.model.UserReputation
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.http.HttpHeaders
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class ReputationRemoteDataSourceImpl(
    private val client: HttpClient,
    private val supabaseConfig: SupabaseConfig
) : ReputationRemoteDataSource {

    override suspend fun fetchReputation(userId: String): UserReputation? {
        val response = client.get("${supabaseConfig.supabaseUrl}/rest/v1/reputacao_usuario?usuario_id=eq.$userId&select=pontos_reputacao,total_reportes_validos") {
            headers {
                append(HttpHeaders.Authorization, "Bearer ${supabaseConfig.supabaseAnonKey}")
                append("apikey", supabaseConfig.supabaseAnonKey)
            }
        }
        val rows: List<ReputationRow> = response.body()
        val row = rows.firstOrNull() ?: return null

        val badges = mutableListOf<Badge>()
        if (row.totalValidReports >= 1) {
            badges.add(Badge("Explorador Atento", "Reportou 1 dado incorreto", 1))
        }
        if (row.totalValidReports >= 5) {
            badges.add(Badge("Guardião da Cidade", "Reportou 5 dados incorretos", 5))
        }
        if (row.totalValidReports >= 20) {
            badges.add(Badge("Curador Oficial", "Reportou 20 dados incorretos", 20))
        }

        return UserReputation(
            reputationPoints = row.reputationPoints,
            totalValidReports = row.totalValidReports,
            badges = badges
        )
    }
}

@Serializable
private data class ReputationRow(
    @SerialName("pontos_reputacao") val reputationPoints: Int,
    @SerialName("total_reportes_validos") val totalValidReports: Int
)