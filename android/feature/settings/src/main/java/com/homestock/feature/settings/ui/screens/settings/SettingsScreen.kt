package com.homestock.feature.settings.ui.screens.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Upload
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.homestock.data.UpdateCheckResult
import com.homestock.data.UpdateService
import com.homestock.data.api.BackupData
import com.homestock.data.api.BackupResult
import com.homestock.data.repository.HomeStockRepository
import com.homestock.data.repository.SettingsRepository
import com.homestock.feature.settings.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

data class BackupUiState(
    val isExporting: Boolean = false,
    val isImporting: Boolean = false,
    val exportResult: BackupData? = null,
    val exportError: String? = null,
    val importResult: BackupResult? = null,
    val importError: String? = null,
    val showExportSuccess: Boolean = false,
    val showImportSuccess: Boolean = false
)

data class SettingsUiState(
    val serverUrl: String = SettingsRepository.DEFAULT_URL,
    val language: String = SettingsRepository.LANG_ZH,
    val showUrlDialog: Boolean = false,
    val appVersion: String = "",
    val isCheckingUpdate: Boolean = false,
    val showUpdateDialog: Boolean = false,
    val updateAvailable: Boolean = false,
    val latestVersion: String = "",
    val releaseNotes: String = "",
    val releaseUrl: String = "",
    val updateError: String = "",
    val backupState: BackupUiState = BackupUiState()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val updateService: UpdateService,
    private val homeStockRepository: HomeStockRepository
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
        checkForUpdate()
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

    fun checkForUpdate() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCheckingUpdate = true, updateError = "")
            when (val result = updateService.checkForBackendUpdate()) {
                is UpdateCheckResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isCheckingUpdate = false,
                        showUpdateDialog = result.updateInfo.hasUpdate,
                        updateAvailable = result.updateInfo.hasUpdate,
                        latestVersion = result.updateInfo.latestVersion,
                        releaseNotes = result.updateInfo.releaseNotes,
                        releaseUrl = result.updateInfo.releaseUrl
                    )
                }
                is UpdateCheckResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isCheckingUpdate = false,
                        updateError = result.message
                    )
                }
            }
        }
    }

    fun hideUpdateDialog() {
        _uiState.value = _uiState.value.copy(showUpdateDialog = false)
    }

    // --- Backup & Restore ---
    fun exportBackup() {
        viewModelScope.launch {
            _uiState.update { it.copy(backupState = it.backupState.copy(isExporting = true, exportError = null, showExportSuccess = false)) }
            val result = homeStockRepository.exportBackup()
            result.fold(
                onSuccess = { data ->
                    _uiState.update { it.copy(backupState = it.backupState.copy(isExporting = false, exportResult = data, showExportSuccess = true)) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(backupState = it.backupState.copy(isExporting = false, exportError = e.message)) }
                }
            )
        }
    }

    fun importBackup(data: BackupData) {
        viewModelScope.launch {
            _uiState.update { it.copy(backupState = it.backupState.copy(isImporting = true, importError = null, showImportSuccess = false)) }
            val result = homeStockRepository.importBackup(data)
            result.fold(
                onSuccess = { res ->
                    _uiState.update { it.copy(backupState = it.backupState.copy(isImporting = false, importResult = res, showImportSuccess = true)) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(backupState = it.backupState.copy(isImporting = false, importError = e.message)) }
                }
            )
        }
    }

    fun clearBackupState() {
        _uiState.update { it.copy(backupState = BackupUiState()) }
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

    // File picker for import
    val gson = Gson()
    val context = LocalContext.current
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (json != null) {
                    val data = gson.fromJson(json, BackupData::class.java)
                    viewModel.importBackup(data)
                }
            } catch (e: Exception) {
                // error handled by viewModel
            }
        }
    }

    // File creator for export
    val fileCreatorLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val data = uiState.backupState.exportResult
            if (data != null) {
                try {
                    val json = gson.toJson(data)
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                    viewModel.clearBackupState()
                } catch (e: Exception) {
                    // error handled by viewModel
                }
            }
        }
    }

    // Auto-trigger save dialog when export succeeds
    LaunchedEffect(uiState.backupState.showExportSuccess) {
        if (uiState.backupState.showExportSuccess && uiState.backupState.exportResult != null) {
            fileCreatorLauncher.launch("homestock_backup_${System.currentTimeMillis()}.json")
        }
    }

    // Auto-dismiss success when import succeeds
    LaunchedEffect(uiState.backupState.showImportSuccess) {
        if (uiState.backupState.showImportSuccess) {
            kotlinx.coroutines.delay(2000)
            viewModel.clearBackupState()
        }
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

            Divider()

            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_check_update)) },
                supportingContent = { Text("${uiState.appVersion}. ${if (uiState.isCheckingUpdate) stringResource(R.string.settings_checking) else ""}") },
                leadingContent = {
                    if (uiState.isCheckingUpdate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Download, contentDescription = null)
                    }
                },
                modifier = Modifier.clickable {
                    viewModel.checkForUpdate()
                }
            )

            Divider()

            // Backup & Restore section
            ListItem(
                headlineContent = { Text("导出备份") },
                supportingContent = { Text("将所有数据导出为 JSON 文件") },
                leadingContent = {
                    if (uiState.backupState.isExporting) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Download, contentDescription = null)
                    }
                },
                modifier = Modifier.clickable {
                    if (!uiState.backupState.isExporting) {
                        viewModel.exportBackup()
                    }
                }
            )

            ListItem(
                headlineContent = { Text("导入备份") },
                supportingContent = { Text("从 JSON 文件恢复数据") },
                leadingContent = {
                    if (uiState.backupState.isImporting) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Upload, contentDescription = null)
                    }
                },
                modifier = Modifier.clickable {
                    if (!uiState.backupState.isImporting) {
                        filePickerLauncher.launch(arrayOf("application/json"))
                    }
                }
            )

            if (uiState.backupState.exportError != null) {
                Text(
                    text = "导出失败: ${uiState.backupState.exportError}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            if (uiState.backupState.importError != null) {
                Text(
                    text = "导入失败: ${uiState.backupState.importError}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "HomeStock v${uiState.appVersion}",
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

    if (uiState.showUpdateDialog) {
        val context = LocalContext.current
        AlertDialog(
            onDismissRequest = { viewModel.hideUpdateDialog() },
            title = { Text(stringResource(R.string.update_available)) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        stringResource(R.string.update_message, uiState.latestVersion, uiState.appVersion)
                    )
                    if (uiState.releaseNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = uiState.releaseNotes.take(500),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uiState.releaseUrl))
                    context.startActivity(intent)
                }) {
                    Text(stringResource(R.string.update_download))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideUpdateDialog() }) {
                    Text(stringResource(R.string.update_later))
                }
            }
        )
    }
}
