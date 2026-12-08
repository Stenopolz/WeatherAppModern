package com.stenopolz.weatherapp.network

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.dataStoreFile
import com.stenopolz.weatherapp.domain.CitiesRepository
import com.stenopolz.weatherapp.network.storage.CitiesSerializer
import com.stenopolz.weatherapp.network.storage.StoredCity
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CitiesModule {

    @Binds
    @Singleton
    abstract fun bindCitiesRepository(
        citiesRepositoryImpl: CitiesRepositoryImpl
    ): CitiesRepository

    companion object {
        @Provides
        @Singleton
        fun provideCitiesDataStore(
            @ApplicationContext context: Context,
        ): DataStore<List<StoredCity>> = DataStoreFactory.create(
            serializer = CitiesSerializer,
            produceFile = { context.dataStoreFile("cities.json") },
        )
    }
}
