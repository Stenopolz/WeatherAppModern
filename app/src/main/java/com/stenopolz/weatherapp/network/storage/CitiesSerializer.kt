package com.stenopolz.weatherapp.network.storage

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.stenopolz.weatherapp.domain.data.LatLon
import com.stenopolz.weatherapp.domain.data.cityId
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

object CitiesSerializer : Serializer<List<StoredCity>> {
    private val json = Json { ignoreUnknownKeys = true }
    private val listSerializer = ListSerializer(StoredCity.serializer())

    /** Used only when no file exists yet (first launch). A saved empty list stays empty. */
    override val defaultValue: List<StoredCity> = listOf(
        seed("Gothenburg", 57.7072326, 11.9670171),
        seed("Stockholm", 59.3251172, 18.0710935),
        seed("Mountain View", 38.0088105, -122.1174648),
        seed("London", 51.5073219, -0.1276474),
        seed("New York", 40.7127281, -74.0060152),
        seed("Berlin", 52.5170365, 13.3888599),
    )

    override suspend fun readFrom(input: InputStream): List<StoredCity> {
        try {
            return json.decodeFromString(listSerializer, input.readBytes().decodeToString())
        } catch (e: SerializationException) {
            throw CorruptionException("Cannot read saved cities", e)
        } catch (e: IllegalArgumentException) {
            throw CorruptionException("Cannot read saved cities", e)
        }
    }

    override suspend fun writeTo(t: List<StoredCity>, output: OutputStream) {
        output.write(json.encodeToString(listSerializer, t).encodeToByteArray())
    }

    private fun seed(name: String, lat: Double, lon: Double) = StoredCity(
        id = cityId(LatLon(lat, lon)),
        name = name,
        lat = lat,
        lon = lon,
    )
}
