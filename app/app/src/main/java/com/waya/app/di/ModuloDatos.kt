package com.waya.app.di

import android.content.Context
import com.waya.app.BuildConfig
import com.waya.app.data.local.SesionLocal
import com.waya.app.data.remote.ClienteRoutes
import com.waya.app.data.remote.OsrmApi
import com.waya.app.data.remote.RoutesApi
import com.waya.app.data.remote.ClienteApi
import com.waya.app.data.remote.WayaApi
import com.waya.app.data.repository.LugarRepository
import com.waya.app.data.repository.LugarRepositoryRemoto
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

// Módulo de Hilt: le explica cómo crear lo que no puede crear solo.
// SingletonComponent = existe una sola vez mientras la app está abierta.
@Module
@InstallIn(SingletonComponent::class)
object ModuloDatos {

    // Retrofit (una sola instancia, con el interceptor del token)
    @Provides
    @Singleton
    fun proveerApi(): WayaApi = ClienteApi.api

    // DataStore de la sesión necesita el Context de la app
    @Provides
    @Singleton
    fun proveerSesionLocal(@ApplicationContext context: Context): SesionLocal = SesionLocal(context)

    // Routes API de Google (ruta óptima del itinerario)
    @Provides
    @Singleton
    fun proveerRoutesApi(@ApplicationContext context: Context): RoutesApi = ClienteRoutes.crear(context)

    // OSRM (OpenStreetMap): ruta sin key, nivel 2
    @Provides
    @Singleton
    fun proveerOsrm(): OsrmApi = OsrmApi.crear()

    // La key de Google Maps sale de local.properties (MAPS_API_KEY) gracias al plugin secrets
    @Provides
    @Named("mapsKey")
    fun proveerMapsKey(): String = BuildConfig.MAPS_API_KEY
}

// Cuando un ViewModel pide un LugarRepository (la interface), Hilt le da la versión remota.
// Para usar los datos de prueba sin backend bastaría con cambiar esta línea.
@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloRepositorios {
    @Binds
    @Singleton
    abstract fun usarLugarRepositorioRemoto(remoto: LugarRepositoryRemoto): LugarRepository
}
