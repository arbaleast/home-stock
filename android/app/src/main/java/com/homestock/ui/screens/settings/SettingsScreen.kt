package com.homestock.ui.screens.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.homestock.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homestock.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

data class SettingsUiState(
    val serverUrl: String = SettingsRepository.DEFAULT_URL,
    val language: String = SettingsRepository.LANG_ZH,
    val showUrlDialog: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState

    init {
        viewModelScope.launch {
            settingsRepository.serverUrl.collect { url ->
                _uiState.value = _uiState.value.copy(serverUrl = url)
            }
        }
        viewModelScope.launch {
            settingsRepository.language.collect { lang ->
                _uiState.value = _uiState.value.copy(language = lang)
            }
        }
    }

    fun showUrlDialog() {
        _uiState.value = _uiState.value.copy(showUrlDialog = true)
    }

    fun hideUrlDialog() {
        _uiState.value = _uiState.value.copy(showUrlDialog = false)
    }

    fun updateServerUrl(url: String) {
        viewModelScope.launch {
            settingsRepository.setServerUrl(url)
            hideUrlDialog()
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            settingsRepository.setLanguage(lang)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToCategory: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToShoppingList: () -> Unit,
    onNavigateToBatchImport: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var tempUrl by remember { mutableStateOf(uiState.serverUrl) }
    var langExpanded by remember { mutableStateOf(false) }

    val langLabels = mapOf(
        SettingsRepository.LANG_ZH to "简体中文",
        SettingsRepository.LANG_EN to "English"
    )

    // Apply locale when language preference changes
    LaunchedEffect(uiState.language) {
        val locale = when (uiState.language) {
            SettingsRepository.LANG_EN -> Locale.ENGLISH
            else -> Locale.SIMPLIFIED_CHINESE
        }
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(locale.toLanguageTag()))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Settings") })

        Column {
            ListItem(
                headlineContent = { Text("Server URL") },
                supportingContent = { Text(uiState.serverUrl) },
                leadingContent = {
                    Icon(Icons.Default.Settings, contentDescription = null)
                },
                modifier = Modifier.clickable {
                    tempUrl = uiState.serverUrl
                    viewModel.showUrlDialog()
                }
            )

            Divider()

            ListItem(
                headlineContent = { Text("Language") },
                supportingContent = { Text(langLabels[uiState.language] ?: "简体中文") },
                leadingContent = {
                    Icon(Icons.Default.Language, contentDescription = null)
                },
                modifier = Modifier.clickable { langExpanded = true }
            )

            DropdownMenu(
                expanded = langExpanded,
                onDismissRequest = { langExpanded = false }
            ) {
                langLabels.forEach { (code, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            viewModel.setLanguage(code)
                            langExpanded = false
                        }
                    )
                }
            }

            Divider()

            ListItem(
                headlineContent = { Text("Categories") },
                supportingContent = { Text("Add/delete item categories") },
                leadingContent = {
                    Icon(Icons.Default.Category, contentDescription = null)
                },
                modifier = Modifier.clickable {
                    onNavigateToCategory()
                }
            )

            Divider()

            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_stats_panel)) },
                supportingContent = { Text(stringResource(R.string.settings_stats_panel_desc)) },
                leadingContent = {
                    Icon(Icons.Default.BarChart, contentDescription = null)
                },
                modifier = Modifier.clickable {
                    onNavigateToStats()
                }
            )

            Divider()

            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_shopping_list)) },
                supportingContent = { Text(stringResource(R.string.settings_shopping_list_desc)) },
                leadingContent = {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null)
                },
                modifier = Modifier.clickable {
                    onNavigateToShoppingList()
                }
            )

            Divider()

            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_batch_import)) },
                supportingContent = { Text(stringResource(R.string.settings_batch_import_desc)) },
                leadingContent = {
                    Icon(Icons.Default.Upload, contentDescription = null)
                },
                modifier = Modifier.clickable {
                    onNavigateToBatchImport()
                }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "HomeStock v0.1.0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(16.dp)
        )
    }

    if (uiState.showUrlDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideUrlDialog() },
            title = { Text("Server URL") },
            text = {
                OutlinedTextField(
                    value = tempUrl,
                    onValueChange = { tempUrl = it },
                    label = { Text("URL") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateServerUrl(tempUrl)
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideUrlDialog() }) {
                    Text("Cancel")
                }
            }
        )
    }
}


