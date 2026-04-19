package com.homestock.feature.forecast.ui.screens.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homestock.feature.forecast.R
import com.homestock.data.model.ConsumptionRecord
import com.homestock.data.model.ForecastItem
import com.homestock.data.repository.HomeStockRepository
import com.homestock.ui.theme.CriticalRed
import com.homestock.ui.theme.NormalGreen
import com.homestock.ui.theme.WarningOrange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ForecastDetailUiState(
    val forecastItem: ForecastItem? = null,
    val consumptionHistory: List<ConsumptionRecord> = emptyList(),
    val totalConsumed: Double = 0.0,
    val avgDailyConsume: Double = 0.0,
    val consumptionDays: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ForecastDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: HomeStockRepository
) : ViewModel() {

    private val itemId: Long = savedStateHandle["itemId"] ?: -1L

    private val _uiState = MutableStateFlow(ForecastDetailUiState())
    val uiState: StateFlow<ForecastDetailUiState> = _uiState

    init {
        loadDetail()
    }

    fun loadDetail() {
        if (itemId < 0) {
            _uiState.value = _uiState.value.copy(error = "Invalid item ID")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            // Load forecast list and find this item
            repository.getForecast(30).collect { result ->
                if (result.isSuccess) {
                    val item = result.getOrNull()?.find { it.itemId == itemId }
                    _uiState.value = _uiState.value.copy(
                        forecastItem = item,
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exceptionOrNull()?.message
                    )
                }
            }
        }
        // Load consumption history from local DB
        viewModelScope.launch {
            try {
                repository.getAllConsumption(
                    java.time.LocalDate.now().minusMonths(3).toString(),
                    java.time.LocalDate.now().toString()
                ).collect { result ->
                    if (result.isSuccess) {
                        val records = result.getOrNull()
                            ?.filter { it.itemId == itemId }
                            ?.sortedBy { it.recordDate }
                            ?: emptyList()

                        val totalConsumed = records.filter { it.recordType == "consume" }
                            .sumOf { it.quantity }
                        val days = records.map { it.recordDate }.distinct().size

                        _uiState.value = _uiState.value.copy(
                            consumptionHistory = records,
                            totalConsumed = totalConsumed,
                            consumptionDays = days
                        )
                    }
                }
            } catch (e: Exception) {
                // Ignore local DB errors, show forecast data anyway
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: ForecastDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(uiState.forecastItem?.name ?: stringResource(R.string.forecast_detail_title)) },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.action_back))
                }
            }
        )

        when {
            uiState.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            uiState.error != null -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(uiState.error ?: "", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.loadDetail() }) { Text(stringResource(R.string.error_retry)) }
                }
            }
            uiState.forecastItem == null -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text(stringResource(R.string.error_not_found)) }
            else -> {
                val item = uiState.forecastItem!!
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Item info card
                    item {
                        ForecastInfoCard(item = item)
                    }

                    // Statistics card
                    item {
                        StatisticsCard(
                            totalConsumed = uiState.totalConsumed,
                            consumptionDays = uiState.consumptionDays,
                            avgDailyConsume = item.avgDailyConsume,
                            daysUntilEmpty = item.daysUntilEmpty
                        )
                    }

                    // Consumption trend chart
                    if (uiState.consumptionHistory.isNotEmpty()) {
                        item {
                            ConsumptionChart(
                                history = uiState.consumptionHistory,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        }

                        // Recent history list
                        items(uiState.consumptionHistory.take(20)) { record ->
                            ConsumptionRecordRow(record = record)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForecastInfoCard(item: ForecastItem) {
    val statusColor = when (item.status) {
        "critical" -> CriticalRed
        "warning" -> WarningOrange
        "normal" -> NormalGreen
        else -> Color.Gray
    }
    val statusText = when (item.status) {
        "critical" -> stringResource(R.string.forecast_status_critical)
        "warning" -> stringResource(R.string.forecast_status_warning)
        "normal" -> stringResource(R.string.forecast_status_normal)
        "insufficient_data" -> stringResource(R.string.forecast_status_insufficient_data)
        "infinite" -> stringResource(R.string.forecast_status_infinite)
        else -> item.status
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(statusColor, shape = MaterialTheme.shapes.small)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = item.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = item.category, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = stringResource(R.string.forecast_current_stock), style = MaterialTheme.typography.bodySmall)
                    Text(text = "${item.currentQty.toInt()} ${stringResource(R.string.unit_default)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = stringResource(R.string.forecast_status), style = MaterialTheme.typography.bodySmall)
                    Text(text = statusText, style = MaterialTheme.typography.titleMedium, color = statusColor, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatisticsCard(
    totalConsumed: Double,
    consumptionDays: Int,
    avgDailyConsume: Double,
    daysUntilEmpty: Int
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = stringResource(R.string.forecast_detail_stats), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(label = stringResource(R.string.forecast_3month_consume), value = String.format("%.1f", totalConsumed))
                StatItem(label = stringResource(R.string.forecast_consume_days), value = "$consumptionDays ${stringResource(R.string.unit_days)}")
                StatItem(label = stringResource(R.string.forecast_avg_daily), value = String.format("%.2f", avgDailyConsume))
                StatItem(label = stringResource(R.string.forecast_days_left), value = if (daysUntilEmpty > 0) "$daysUntilEmpty ${stringResource(R.string.unit_days)}" else "--")
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ConsumptionChart(
    history: List<ConsumptionRecord>,
    modifier: Modifier = Modifier
) {
    val chartColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = stringResource(R.string.forecast_consumption_trend), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val consumeRecords = history.filter { it.recordType == "consume" }
                if (consumeRecords.isEmpty()) return@Canvas

                val maxQty = consumeRecords.maxOfOrNull { it.quantity } ?: 1.0
                val chartHeight = size.height
                val chartWidth = size.width
                val barWidth = (chartWidth / consumeRecords.size).coerceAtLeast(4.dp.toPx())

                // Draw grid lines
                for (i in 0..4) {
                    val y = chartHeight * i / 4
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(chartWidth, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Draw bars
                consumeRecords.forEachIndexed { index, record ->
                    val barHeight = (record.quantity / maxQty * chartHeight * 0.9).toFloat()
                    val x = index * barWidth
                    drawRect(
                        color = chartColor,
                        topLeft = Offset(x + 2.dp.toPx(), chartHeight - barHeight),
                        size = Size(barWidth - 4.dp.toPx(), barHeight)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsumptionRecordRow(record: ConsumptionRecord) {
    val isConsume = record.recordType == "consume"
    val typeColor = if (isConsume) WarningOrange else NormalGreen
    val typeText = if (isConsume) stringResource(R.string.consume_type_consume) else stringResource(R.string.consume_type_add)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = record.recordDate, style = MaterialTheme.typography.bodyMedium)
                Text(text = typeText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = "${if (isConsume) "-" else "+"}${record.quantity}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = typeColor
            )
        }
    }
}
