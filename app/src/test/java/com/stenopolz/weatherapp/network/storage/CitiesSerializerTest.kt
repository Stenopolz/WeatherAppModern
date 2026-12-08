package com.stenopolz.weatherapp.network.storage

import androidx.datastore.core.CorruptionException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class CitiesSerializerTest {

    @Test
    fun `corrupt input throws CorruptionException`() = runTest {
        shouldThrow<CorruptionException> {
            CitiesSerializer.readFrom(ByteArrayInputStream("not json".toByteArray()))
        }
    }

    @Test
    fun `written list is read back unchanged`() = runTest {
        val cities = listOf(StoredCity("1.0000,2.0000", "Somewhere", 1.0, 2.0, country = "SE"))
        val output = ByteArrayOutputStream()
        CitiesSerializer.writeTo(cities, output)

        CitiesSerializer.readFrom(ByteArrayInputStream(output.toByteArray())) shouldBe cities
    }

    @Test
    fun `empty list is read back as empty`() = runTest {
        val output = ByteArrayOutputStream()
        CitiesSerializer.writeTo(emptyList(), output)

        CitiesSerializer.readFrom(ByteArrayInputStream(output.toByteArray())) shouldBe emptyList()
    }
}
