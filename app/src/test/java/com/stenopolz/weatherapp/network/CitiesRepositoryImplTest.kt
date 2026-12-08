package com.stenopolz.weatherapp.network

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import com.stenopolz.weatherapp.domain.data.City
import com.stenopolz.weatherapp.domain.data.LatLon
import com.stenopolz.weatherapp.domain.data.cityId
import com.stenopolz.weatherapp.network.storage.CitiesSerializer
import com.stenopolz.weatherapp.network.storage.StoredCity
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CitiesRepositoryImplTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private val jobs = mutableListOf<Job>()
    private val file: File by lazy { File(tempFolder.root, "cities.json") }

    private val parisLocation = LatLon(48.8566, 2.3522)
    private val paris = City(cityId(parisLocation), "Paris", parisLocation, country = "FR")

    private fun newDataStore(): Pair<DataStore<List<StoredCity>>, Job> {
        val job = Job()
        jobs += job
        val dataStore = DataStoreFactory.create(
            serializer = CitiesSerializer,
            scope = CoroutineScope(Dispatchers.IO + job),
            produceFile = { file },
        )
        return dataStore to job
    }

    private fun newRepository() = CitiesRepositoryImpl(newDataStore().first)

    @After
    fun tearDown() = runBlocking {
        jobs.forEach { it.cancelAndJoin() }
    }

    @Test
    fun `new install is seeded with the 6 default cities`() = runTest {
        val cities = newRepository().getCities().first()
        cities.map { it.name } shouldBe listOf(
            "Gothenburg", "Stockholm", "Mountain View", "London", "New York", "Berlin",
        )
    }

    @Test
    fun `addCity appends to the end of the list`() = runTest {
        val repository = newRepository()
        repository.addCity(paris)

        val cities = repository.getCities().first()
        cities shouldHaveSize 7
        cities.last() shouldBe paris
    }

    @Test
    fun `adding a city with an existing id is ignored`() = runTest {
        val repository = newRepository()
        repository.addCity(paris)
        repository.addCity(paris.copy(name = "Paris again"))

        val cities = repository.getCities().first()
        cities shouldHaveSize 7
        cities.last().name shouldBe "Paris"
    }

    @Test
    fun `removeCity removes the city`() = runTest {
        val repository = newRepository()
        val london = repository.getCities().first().first { it.name == "London" }

        repository.removeCity(london.id)

        val cities = repository.getCities().first()
        cities shouldHaveSize 5
        cities.none { it.id == london.id } shouldBe true
    }

    @Test
    fun `removing all cities leaves an empty list that is not re-seeded`() = runTest {
        val (dataStore, job) = newDataStore()
        val repository = CitiesRepositoryImpl(dataStore)
        repository.getCities().first().forEach { repository.removeCity(it.id) }
        repository.getCities().first() shouldBe emptyList()

        job.cancelAndJoin()

        newRepository().getCities().first() shouldBe emptyList()
    }

    @Test
    fun `getCityById returns the matching city or null`() = runTest {
        val repository = newRepository()
        repository.addCity(paris)

        repository.getCityById(paris.id) shouldBe paris
        repository.getCityById("0.0000,0.0000") shouldBe null
    }
}
