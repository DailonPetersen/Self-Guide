package com.selfguide.data.remote

import com.selfguide.domain.model.PlaceSuggestion
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

fun createPlacesHttpClient(): HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}

@Serializable
internal data class AutocompleteResponse(
    val status: String = "",
    val predictions: List<AutocompletePrediction> = emptyList()
)

@Serializable
internal data class AutocompletePrediction(
    @SerialName("place_id") val placeId: String = "",
    val description: String = "",
    @SerialName("structured_formatting") val structuredFormatting: StructuredFormatting? = null
)

@Serializable
internal data class StructuredFormatting(
    @SerialName("main_text") val mainText: String = "",
    @SerialName("secondary_text") val secondaryText: String = ""
)

@Serializable
internal data class DetailsResponse(
    val status: String = "",
    val result: DetailsResult? = null
)

@Serializable
internal data class DetailsResult(
    val name: String = "",
    @SerialName("formatted_address") val formattedAddress: String = "",
    val geometry: Geometry? = null
)

@Serializable
internal data class Geometry(
    val location: Location? = null
)

@Serializable
internal data class Location(
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

class PlaceSearchDataSourceImpl(
    private val httpClient: HttpClient,
    private val apiKey: String,
    private val language: String = "pt-BR"
) : PlaceSearchDataSource {
    override suspend fun search(input: String): List<PlaceSuggestion> = autocomplete(input, types = null)

    override suspend fun searchCities(input: String): List<PlaceSuggestion> =
        autocomplete(input, types = "(cities)")

    private suspend fun autocomplete(input: String, types: String?): List<PlaceSuggestion> {
        if (apiKey.isBlank() || input.isBlank()) return emptyList()

        val response = withoutRequestDetails {
            httpClient.get("https://maps.googleapis.com/maps/api/place/autocomplete/json") {
                parameter("input", input)
                parameter("types", types)
                parameter("language", language)
                parameter("key", apiKey)
            }.body<AutocompleteResponse>()
        }
        checkStatus(response.status)

        return response.predictions.map { prediction ->
            PlaceSuggestion(
                placeId = prediction.placeId,
                name = prediction.structuredFormatting?.mainText ?: prediction.description,
                address = prediction.structuredFormatting?.secondaryText ?: ""
            )
        }
    }

    override suspend fun getPlaceDetails(placeId: String): PlaceSuggestion? {
        if (apiKey.isBlank() || placeId.isBlank()) return null

        val response = withoutRequestDetails {
            httpClient.get("https://maps.googleapis.com/maps/api/place/details/json") {
                parameter("place_id", placeId)
                parameter("fields", "name,formatted_address,geometry")
                parameter("language", language)
                parameter("key", apiKey)
            }.body<DetailsResponse>()
        }
        checkStatus(response.status)

        val result = response.result ?: return null
        return PlaceSuggestion(
            placeId = placeId,
            name = result.name.ifBlank { result.formattedAddress },
            address = result.formattedAddress,
            latitude = result.geometry?.location?.lat,
            longitude = result.geometry?.location?.lng
        )
    }

    // Errors such as REQUEST_DENIED come with HTTP 200 and no results.
    private fun checkStatus(status: String) {
        check(status == "OK" || status == "ZERO_RESULTS") { "Places API status: $status" }
    }

    // The key travels in the URL, which exception messages may quote: only the type leaves this class.
    private suspend fun <T> withoutRequestDetails(request: suspend () -> T): T = try {
        request()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw IllegalStateException("Places API request failed: ${e::class.simpleName}")
    }
}
