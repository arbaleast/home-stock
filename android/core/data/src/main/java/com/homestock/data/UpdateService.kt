package com.homestock.data

import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.homestock.data.api.HomeStockApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

data class UpdateInfo(
    val hasUpdate: Boolean = false,
    val currentVersion: String = "",
    val latestVersion: String = "",
    val releaseNotes: String = "",
    val releaseUrl: String = ""
)

sealed class UpdateCheckResult {
    data class Success(val updateInfo: UpdateInfo) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

@Singleton
class UpdateService @Inject constructor(
    private val versionChecker: VersionChecker,
    private val api: HomeStockApi
) {
    companion object {
        private const val TAG = "UpdateService"
        private const val GITHUB_API_URL = "https://api.github.com/repos/arbaleast/home-stock/releases/latest"
    }

    private val _updateInfo = MutableStateFlow(UpdateInfo())
    val updateInfo: StateFlow<UpdateInfo> = _updateInfo.asStateFlow()

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    data class GitHubRelease(
        @SerializedName("tag_name") val tagName: String?,
        @SerializedName("body") val body: String?,
        @SerializedName("html_url") val htmlUrl: String?
    )

    suspend fun checkForUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(GITHUB_API_URL)
                .header("Accept", "application/vnd.github+json")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "GitHub API error: ${response.code}")
                    return@withContext UpdateCheckResult.Error("HTTP ${response.code}")
                }

                val body = response.body?.string() ?: return@withContext UpdateCheckResult.Error("Empty response")
                val release = gson.fromJson(body, GitHubRelease::class.java)

                val latestVersion = release.tagName?.removePrefix("v") ?: return@withContext UpdateCheckResult.Error("No version tag")
                val currentVersion = versionChecker.getAppVersion()
                val hasUpdate = isNewerVersion(latestVersion, currentVersion)

                val info = UpdateInfo(
                    hasUpdate = hasUpdate,
                    currentVersion = currentVersion,
                    latestVersion = latestVersion,
                    releaseNotes = release.body ?: "",
                    releaseUrl = release.htmlUrl ?: "https://github.com/arbaleast/home-stock/releases"
                )
                _updateInfo.value = info
                UpdateCheckResult.Success(info)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to check for update", e)
            UpdateCheckResult.Error(e.message ?: "Unknown error")
        }
    }

    suspend fun checkForBackendUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val response = api.healthCheck()
            if (response.isSuccessful) {
                val healthInfo = response.body()
                if (healthInfo != null) {
                    val currentVersion = versionChecker.getAppVersion()
                    val serverVersion = healthInfo.version ?: return@withContext UpdateCheckResult.Error("No version in response")
                    val hasUpdate = isNewerVersion(serverVersion, currentVersion)
                    val info = UpdateInfo(
                        hasUpdate = hasUpdate,
                        currentVersion = currentVersion,
                        latestVersion = serverVersion,
                        releaseUrl = "https://github.com/arbaleast/home-stock/releases"
                    )
                    _updateInfo.value = info
                    UpdateCheckResult.Success(info)
                } else {
                    UpdateCheckResult.Error("Empty response")
                }
            } else {
                UpdateCheckResult.Error("HTTP ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Backend health check failed", e)
            UpdateCheckResult.Error(e.message ?: "Unknown error")
        }
    }

    private fun isNewerVersion(server: String, current: String): Boolean {
        val serverParts = server.removePrefix("v").split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = current.removePrefix("v").split(".").mapNotNull { it.toIntOrNull() }
        if (serverParts.isEmpty() || currentParts.isEmpty()) return false
        for (i in 0 until maxOf(serverParts.size, currentParts.size)) {
            val s = serverParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (s > c) return true
            if (s < c) return false
        }
        return false
    }
}
