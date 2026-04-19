package com.homestock

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.homestock.feature.settings.ui.screens.log.LogStore
import com.homestock.data.UpdateService
import com.homestock.data.repository.HomeStockRepository
import com.homestock.data.repository.SettingsRepository
import com.homestock.ui.navigation.HomeStockNavHost
import com.homestock.ui.navigation.HomeStockNavigation
import com.homestock.ui.theme.HomeStockTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var homeStockRepository: HomeStockRepository

    @Inject
    lateinit var updateService: UpdateService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply saved locale synchronously before first composition
        applyLocaleSync()

        // Initial sync on first launch
        CoroutineScope(Dispatchers.IO).launch {
            val result = homeStockRepository.sync()
            LogStore.i("HomeStock", "Sync result: $result")
        }

        // Auto check for updates on startup (silent - user can view in Settings)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateService.checkForBackendUpdate()
            } catch (e: Exception) {
                LogStore.w("HomeStock", "Update check failed: ${e.message}")
            }
        }

        setContent {
            val language by settingsRepository.language.collectAsState(initial = SettingsRepository.LANG_ZH)
            HomeStockTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    key(language) {
                        HomeStockNavigation()
                    }
                }
            }
        }
    }

    private fun applyLocaleSync() {
        try {
            val lang = runBlocking {
                settingsRepository.language.first()
            }
            val locale = when (lang) {
                SettingsRepository.LANG_EN -> Locale.ENGLISH
                else -> Locale.SIMPLIFIED_CHINESE
            }
            AppCompatDelegate.setApplicationLocales(
                androidx.core.os.LocaleListCompat.forLanguageTags(locale.toLanguageTag())
            )
        } catch (e: Exception) {
            // Fallback: use default
        }
    }
}
