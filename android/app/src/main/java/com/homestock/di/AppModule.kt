package com.homestock.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.homestock.data.api.HomeStockApi
import com.homestock.data.local.AppDatabase
import com.homestock.data.repository.HomeStockRepository
import com.homestock.data.repository.settingsDataStore
import com.homestock.data.sync.SyncManager
import com.homestock.widget.WidgetUpdater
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

    @Provides
    @Singleton
    fun provideSyncManager(
        @ApplicationContext context: Context,
        api: HomeStockApi,
        db: AppDatabase,
        widgetUpdater: WidgetUpdater
    ): SyncManager {
        return SyncManager(context, api, db, widgetUpdater)
    }

    @Provides
    @Singleton
    fun provideWidgetUpdater(
        @ApplicationContext context: Context,
        db: AppDatabase
    ): WidgetUpdater {
        return WidgetUpdater(context, db)
    }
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
            android.util.Log.d("HomeStock", "resolveServerUrl -> $serverUrl")
            val basePath = serverUrl.removePrefix("http://").removePrefix("https://").substringAfter("/")
            val pathSegments = originalRequest.url.encodedPathSegments
            android.util.Log.d("HomeStock", "basePath=$basePath pathSegments=$pathSegments")
            val javaUrl = URL(serverUrl)
            val host = javaUrl.host ?: serverUrl
            val port = if (javaUrl.port == -1) 8084 else javaUrl.port
            android.util.Log.d("HomeStock", "host=$host port=$port")
            val newUrlBuilder = HttpUrl.Builder()
                .scheme("http")
                .host(host)
                .port(port)
                .encodedPath("/$basePath")
            pathSegments.forEach { segment -> newUrlBuilder.addEncodedPathSegment(segment) }
            originalRequest.url.query?.let { newUrlBuilder.query(it) }
            val newUrl = newUrlBuilder.build()
            android.util.Log.d("HomeStock", "URL rewrite: ${originalRequest.url} -> $newUrl")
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
        val cleanHost = noScheme.substringBefore(":").substringBefore("/")
        val port = noScheme.substringAfter(":", "8084").substringBefore("/")
        return "http://$cleanHost:$port/api/v1"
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
    fun provideRepository(syncManager: SyncManager): HomeStockRepository {
        return HomeStockRepository(syncManager)
    }
}
