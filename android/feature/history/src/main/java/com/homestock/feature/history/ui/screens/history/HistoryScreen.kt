package com.homestock.feature.history.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homestock.feature.history.R
import com.homestock.data.model.ConsumptionRecord
import com.homestock.data.repository.HomeStockRepository
import com.homestock.ui.theme.CriticalRed
import com.homestock.ui.theme.NormalGreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class HistoryUiState(
    val records: List<ConsumptionRecord> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val fromDate: String = LocalDate.now().minusMonths(1).format(DateTimeFormatter.ISO_LOCAL_DATE),
    val toDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: HomeStockRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState

    init { load() }

    fun load() {
        val state = _uiState.value
        _uiState.value = state.copy(isLoading = true, error = null)
        viewModelScope.launch {
            repository.getAllConsumption(state.fromDate, state.toDate).collect { result ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    records = result.getOrNull() ?: emptyList(),
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun setFromDate(date: String) {
        _uiState.value = _uiState.value.copy(fromDate = date)
        load()
    }

    fun setToDate(date: String) {
        _uiState.value = _uiState.value.copy(toDate = date)
        load()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onNavigateBack: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.screen_history_title)) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Text("\u2190") } },
            actions = { TextButton(onClick = { viewModel.load() }) { Text(stringResource(R.string.refresh)) } }
        )

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = uiState.fromDate,
                onValueChange = { viewModel.setFromDate(it) },
                label = { Text(stringResource(R.string.history_start)) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Text(stringResource(R.string.history_to), modifier = Modifier.align(Alignment.CenterVertically))
            OutlinedTextField(
                value = uiState.toDate,
                onValueChange = { viewModel.setToDate(it) },
                label = { Text(stringResource(R.string.history_end)) },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        when {
            uiState.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            uiState.error != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(uiState.error ?: "", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.load() }) { Text(stringResource(R.string.error_retry)) }
                }
            }
            uiState.records.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.screen_empty)) }
            else -> {
                val grouped = uiState.records.groupBy { it.recordDate }
                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    grouped.forEach { (date, records) ->
                        item {
                            Text(date, style = MaterialTheme.typography.labelMedium, color = Color.Gray, modifier = Modifier.padding(vertical = 4.dp))
                        }
                        items(records) { record -> HistoryRecordCard(record) }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryRecordCard(record: ConsumptionRecord) {
    val isPurchase = record.recordType == "purchase"
    val color = if (isPurchase) NormalGreen else CriticalRed
    val label = if (isPurchase) "\u5165\u5e93" else "\u6d88\u8d39"

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).background(color, RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(record.itemName ?: "ID:${record.itemId}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            }
            Text(
                text = if (isPurchase) "+${record.quantity.toInt()}" else "-${record.quantity.toInt()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
