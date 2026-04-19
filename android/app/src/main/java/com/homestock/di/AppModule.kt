package com.homestock.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.homestock.feature.settings.ui.screens.log.LogStore
import com.homestock.data.api.HomeStockApi
import com.homestock.data.UpdateService
import com.homestock.data.local.AppDatabase
import com.homestock.data.local.LocalDataSource
import com.homestock.data.remote.RemoteDataSource
import com.homestock.data.repository.HomeStockRepository
import com.homestock.data.repository.settingsDataStore
import com.homestock.data.sync.SyncManager
import com.homestock.data.widget.WidgetUpdater
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.URL
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class WidgetModule {
    @Binds
    @Singleton
    abstract fun provideWidgetUpdater(
        impl: com.homestock.widget.WidgetUpdater
    ): WidgetUpdater
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.settingsDataStore
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(dataStore: DataStore<Preferences>): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val urlInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            val serverUrl = resolveServerUrl(dataStore)
            LogStore.d("Network", "resolveServerUrl -> $serverUrl")
            val javaUrl = URL(serverUrl)
            val basePath = javaUrl.path ?: "/"
            val pathSegments = originalRequest.url.encodedPathSegments
            LogStore.d("Network", "basePath=$basePath pathSegments=$pathSegments")
            val host = javaUrl.host ?: serverUrl
            val port = if (javaUrl.port == -1) 8084 else javaUrl.port
            LogStore.d("Network", "host=$host port=$port")
            val newUrlBuilder = HttpUrl.Builder()
                .scheme("http")
                .host(host)
                .port(port)
                .encodedPath(basePath)
            pathSegments.forEach { segment -> newUrlBuilder.addEncodedPathSegment(segment) }
            originalRequest.url.query?.let { newUrlBuilder.query(it) }
            val newUrl = newUrlBuilder.build()
            LogStore.d("Network", "URL rewrite: ${originalRequest.url} -> $newUrl")
            chain.proceed(originalRequest.newBuilder().url(newUrl).build())
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(urlInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private fun resolveServerUrl(dataStore: DataStore<Preferences>): String {
        val prefs = runBlocking { dataStore.data.first() }
        val urlString = prefs[stringPreferencesKey("server_url")] ?: "http://10.0.2.2:8084"
        val noScheme = urlString.removePrefix("http://").removePrefix("https://")
        val hostAndPort = noScheme.substringBefore("/").substringBefore("?")
        val urlPath = noScheme.removePrefix(hostAndPort)
        // If user provided a path (e.g. /api/v1), use it; otherwise default to /api/v1
        val basePath = if (urlPath.isNotEmpty()) urlPath else "/api/v1"
        return "http://$hostAndPort$basePath"
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("http://localhost:8084/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideHomeStockApi(retrofit: Retrofit): HomeStockApi {
        return retrofit.create(HomeStockApi::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Provides
    @Singleton
    fun provideRepository(
        syncManager: SyncManager,
        remoteDataSource: com.homestock.data.remote.RemoteDataSource
    ): HomeStockRepository {
        return HomeStockRepository(syncManager, remoteDataSource)
    }
}
