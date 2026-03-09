package com.aikosh.krishidrishti.di

import android.content.Context
import com.aikosh.krishidrishti.data.local.db.KrishiDatabase
import com.aikosh.krishidrishti.data.local.db.dao.CropDao
import com.aikosh.krishidrishti.data.local.db.dao.DiseaseDao
import com.aikosh.krishidrishti.data.local.db.dao.FaqDao
import com.aikosh.krishidrishti.data.local.db.dao.FertilizerDao
import com.aikosh.krishidrishti.data.local.db.dao.ScanHistoryDao
import com.aikosh.krishidrishti.data.local.db.dao.SoilTestDao
import com.aikosh.krishidrishti.data.ml.PlantDiseaseClassifier
import com.aikosh.krishidrishti.data.remote.api.WeatherApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return HttpClient(Android) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    prettyPrint = false
                })
            }
            install(Logging) {
                level = LogLevel.INFO
            }
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KrishiDatabase {
        return KrishiDatabase.getInstance(context)
    }

    @Provides
    fun provideScanHistoryDao(database: KrishiDatabase): ScanHistoryDao {
        return database.scanHistoryDao()
    }

    @Provides
    fun provideCropDao(database: KrishiDatabase): CropDao {
        return database.cropDao()
    }

    @Provides
    fun provideDiseaseDao(database: KrishiDatabase): DiseaseDao {
        return database.diseaseDao()
    }

    @Provides
    fun provideFaqDao(database: KrishiDatabase): FaqDao {
        return database.faqDao()
    }

    @Provides
    fun provideSoilTestDao(database: KrishiDatabase): SoilTestDao {
        return database.soilTestDao()
    }

    @Provides
    fun provideFertilizerDao(database: KrishiDatabase): FertilizerDao {
        return database.fertilizerDao()
    }

    @Provides
    @Singleton
    fun providePlantDiseaseClassifier(@ApplicationContext context: Context): PlantDiseaseClassifier {
        return PlantDiseaseClassifier(context)
    }

    @Provides
    @Singleton
    fun provideWeatherApi(client: HttpClient): WeatherApi {
        return WeatherApi(client)
    }
}
