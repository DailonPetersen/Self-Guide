package com.selfguide.places

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

fun createPlacesHttpClient(): HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}

@Serializable
data class PlaceSuggestion(
    val placeId: String,
    val name: String,
    val address: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null
)

internal class AutocompleteResponse(
    val predictions: List<AutocompletePrediction> = emptyList()
)

internal class AutocompletePrediction(
    val place_id: String = "",
    val description: String = "",
    val structured_formatting: StructuredFormatting? = null
)

internal class StructuredFormatting(
    val main_text: String = "",
    val secondary_text: String = ""
)

internal class DetailsResponse(
    val result: DetailsResult? = null
)

internal class DetailsResult(
    val name: String = "",
    val formatted_address: String = "",
    val geometry: Geometry? = null
)

internal class Geometry(
    val location: Location? = null
)

internal class Location(
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

class PlacesAutocompleteClient(
    private val httpClient: HttpClient,
    private val apiKey: String,
    private val language: String = "pt-BR"
) {
    suspend fun search(input: String): List<PlaceSuggestion> {
        if (apiKey.isBlank() || input.isBlank()) return emptyList()

        val response = httpClient.get("https://maps.googleapis.com/maps/api/place/autocomplete/json") {
            parameter("input", input)
            parameter("language", language)
            parameter("key", apiKey)
        }.body<AutocompleteResponse>()

        return response.predictions.map { prediction ->
            PlaceSuggestion(
                placeId = prediction.place_id,
                name = prediction.structured_formatting?.main_text ?: prediction.description,
                address = prediction.structured_formatting?.secondary_text ?: ""
            )
        }
    }

    suspend fun getPlaceDetails(placeId: String): PlaceSuggestion? {
        if (apiKey.isBlank() || placeId.isBlank()) return null

        val response = httpClient.get("https://maps.googleapis.com/maps/api/place/details/json") {
            parameter("place_id", placeId)
            parameter("fields", "name,formatted_address,geometry")
            parameter("language", language)
            parameter("key", apiKey)
        }.body<DetailsResponse>()

        val result = response.result ?: return null
        return PlaceSuggestion(
            placeId = placeId,
            name = result.name.ifBlank { result.formatted_address },
            address = result.formatted_address,
            latitude = result.geometry?.location?.lat,
            longitude = result.geometry?.location?.lng
        )
    }
}
