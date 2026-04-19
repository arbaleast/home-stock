package com.homestock.feature.additem.ui.screens.batchimport

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homestock.feature.additem.R
import com.homestock.data.model.BatchItem
import com.homestock.data.repository.HomeStockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BatchRow(
    val barcode: String = "",
    val name: String = "",
    val brand: String = "",
    val categoryId: String = "",
    val unit: String = "瓶",
    val threshold: String = "2",
    val expiryDays: String = "0"
)

data class BatchImportUiState(
    val rows: List<BatchRow> = listOf(BatchRow()),
    val isLoading: Boolean = false,
    val result: BatchImportResult? = null,
    val error: String? = null
)

data class BatchImportResult(
    val imported: Int,
    val skipped: Int,
    val errors: List<String>
)

@HiltViewModel
class BatchImportViewModel @Inject constructor(
    private val repository: HomeStockRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BatchImportUiState())
    val uiState: StateFlow<BatchImportUiState> = _uiState

    fun addRow() {
        _uiState.value = _uiState.value.copy(rows = _uiState.value.rows + BatchRow())
    }

    fun removeRow(index: Int) {
        if (_uiState.value.rows.size > 1) {
            _uiState.value = _uiState.value.copy(rows = _uiState.value.rows.toMutableList().apply { removeAt(index) })
        }
    }

    fun updateRow(index: Int, row: BatchRow) {
        _uiState.value = _uiState.value.copy(
            rows = _uiState.value.rows.toMutableList().apply { this[index] = row }
        )
    }

    fun submit() {
        val rows = _uiState.value.rows
        val validRows = rows.filter { it.barcode.isNotBlank() && it.name.isNotBlank() && it.categoryId.isNotBlank() }

        if (validRows.isEmpty()) {
            _uiState.value = _uiState.value.copy(error = "\u8bf7\u81f3\u5c11\u586b\u5199\u6761\u7801\u3001\u540d\u79f0\u3001\u54c1\u7c7b")
            return
        }

        val items = validRows.mapNotNull { r ->
            val catId = r.categoryId.toLongOrNull() ?: return@mapNotNull null
            BatchItem(
                barcode = r.barcode,
                name = r.name,
                brand = r.brand.ifBlank { null },
                categoryId = catId,
                unit = r.unit.ifBlank { "件" },
                threshold = r.threshold.toIntOrNull() ?: 2,
                expiryDays = r.expiryDays.toIntOrNull() ?: 0
            )
        }

        _uiState.value = _uiState.value.copy(isLoading = true, error = null, result = null)
        viewModelScope.launch {
            repository.batchImportItems(items).fold(
                onSuccess = { resp ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        result = BatchImportResult(resp.imported, resp.skipped ?: 0, resp.errors ?: emptyList())
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
            )
        }
    }

    fun clearResult() {
        _uiState.value = _uiState.value.copy(result = null, rows = listOf(BatchRow()))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchImportScreen(
    onNavigateBack: () -> Unit,
    viewModel: BatchImportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (uiState.result != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearResult()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.screen_batch_import)) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Text("\u2190") } }
        )

        if (uiState.result != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Card(modifier = Modifier.padding(32.dp)) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("\u2705 ${stringResource(R.string.result_import)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        Text(stringResource(R.string.result_success, uiState.result!!.imported), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.result_skip, uiState.result!!.skipped), style = MaterialTheme.typography.bodyMedium)
                        if (uiState.result!!.errors.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            uiState.result!!.errors.take(3).forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(uiState.rows) { index, row ->
                BatchItemCard(
                    index = index,
                    row = row,
                    onUpdate = { viewModel.updateRow(index, it) },
                    onRemove = { viewModel.removeRow(index) },
                    canRemove = uiState.rows.size > 1
                )
            }

            item {
                OutlinedButton(
                    onClick = { viewModel.addRow() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.btn_add_row))
                }
            }
        }

        uiState.error?.let { e ->
            Text(e, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 16.dp))
        }

        Button(
            onClick = { viewModel.submit() },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            enabled = !uiState.isLoading
        ) {
            if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text(stringResource(R.string.batch_import_submit))
        }
    }
}

@Composable
fun BatchItemCard(
    index: Int,
    row: BatchRow,
    onUpdate: (BatchRow) -> Unit,
    onRemove: () -> Unit,
    canRemove: Boolean
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.batch_import_item_index, index + 1), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                if (canRemove) IconButton(onClick = onRemove) { Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.error) }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = row.barcode, onValueChange = { onUpdate(row.copy(barcode = it)) },
                    label = { Text(stringResource(R.string.add_item_barcode)) },
                    modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = row.name, onValueChange = { onUpdate(row.copy(name = it)) },
                    label = { Text(stringResource(R.string.add_item_name)) },
                    modifier = Modifier.weight(1f), singleLine = true)
            }

            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = row.brand, onValueChange = { onUpdate(row.copy(brand = it)) },
                    label = { Text(stringResource(R.string.add_item_brand)) },
                    modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = row.categoryId, onValueChange = { onUpdate(row.copy(categoryId = it)) },
                    label = { Text(stringResource(R.string.add_item_category)) },
                    modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }

            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = row.unit, onValueChange = { onUpdate(row.copy(unit = it)) },
                    label = { Text(stringResource(R.string.add_item_unit)) },
                    modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = row.threshold, onValueChange = { onUpdate(row.copy(threshold = it)) },
                    label = { Text(stringResource(R.string.add_item_threshold)) },
                    modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = row.expiryDays, onValueChange = { onUpdate(row.copy(expiryDays = it)) },
                    label = { Text(stringResource(R.string.add_item_expiry_days)) },
                    modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            }
        }
    }
}
