package com.homestock

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.homestock.data.UpdateService
import com.homestock.data.repository.HomeStockRepository
import com.homestock.data.repository.SettingsRepository
import com.homestock.ui.navigation.HomeStockNavHost
import com.homestock.ui.navigation.HomeStockNavigation
import com.homestock.ui.theme.HomeStockTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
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

        // Apply saved locale
        applyLocale()

        // Initial sync on first launch
        CoroutineScope(Dispatchers.IO).launch {
            val result = homeStockRepository.sync()
            android.util.Log.d("HomeStock", "Sync result: $result")
        }

        // Auto check for updates on startup (silent - user can view in Settings)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateService.checkForBackendUpdate()
            } catch (e: Exception) {
                android.util.Log.d("HomeStock", "Update check failed: ${e.message}")
            }
        }

        setContent {
            HomeStockTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HomeStockNavigation()
                }
            }
        }
    }

    private fun applyLocale() {
        CoroutineScope(Dispatchers.IO).launch {
            val lang = settingsRepository.language.first()
            val locale = when (lang) {
                SettingsRepository.LANG_EN -> Locale.ENGLISH
                else -> Locale.SIMPLIFIED_CHINESE
            }
            AppCompatDelegate.setApplicationLocales(
                androidx.core.os.LocaleListCompat.forLanguageTags(locale.toLanguageTag())
            )
        }
    }
}
