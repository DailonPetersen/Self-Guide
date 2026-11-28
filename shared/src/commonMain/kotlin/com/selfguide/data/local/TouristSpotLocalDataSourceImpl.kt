package com.selfguide.data.local

import com.selfguide.data.mapper.toDomain
import com.selfguide.database.LocalDatabase
import com.selfguide.domain.model.TouristSpot

class TouristSpotLocalDataSourceImpl(
    private val localDb: LocalDatabase?
) : TouristSpotLocalDataSource {

    override fun getActivePoints(): List<TouristSpot> =
        localDb?.pontoLocalQueries?.pontosAtivos()?.executeAsList()?.map { it.toDomain() } ?: emptyList()

    override fun getSubstitutePoints(): List<TouristSpot> =
        localDb?.pontoLocalQueries?.substitutos()?.executeAsList()?.map { it.toDomain() } ?: emptyList()

    override fun getLocalContentHashes(): List<Pair<String, String>> =
        localDb?.pontoLocalQueries?.conteudoLocal()?.executeAsList()?.map { it.id to it.content_hash } ?: emptyList()

    override fun invalidateByHash(pointId: String, newHash: String) {
        localDb?.pontoLocalQueries?.invalidarPorHash(pontoId = pointId, novoHash = newHash)
    }

    override fun getPendingSyncPointIds(): List<String> =
        localDb?.pontoLocalQueries?.pendentesSincronizacao()?.executeAsList()?.map { it.id } ?: emptyList()

    override fun markSynced(pointId: String) {
        localDb?.pontoLocalQueries?.marcarSincronizado(pointId)
    }
}