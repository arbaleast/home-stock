package com.homestock.feature.forecast.ui.screens.forecast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.homestock.data.model.ForecastItem
import com.homestock.data.repository.HomeStockRepository
import com.homestock.feature.forecast.R
import com.homestock.ui.theme.CriticalRed
import com.homestock.ui.theme.WarningOrange
import com.homestock.ui.theme.NormalGreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ForecastUiState(
    val forecasts: List<ForecastItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val allItemsInsufficientData: Boolean = false // true when forecasts exist but all have insufficient_data status
)

@HiltViewModel
class ForecastViewModel @Inject constructor(
    private val repository: HomeStockRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForecastUiState())
    val uiState: StateFlow<ForecastUiState> = _uiState

    init {
        loadForecast()
    }

    fun loadForecast() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getForecast().collect { result ->
                if (result.isSuccess) {
                    val forecasts = result.getOrNull() ?: emptyList()
                    val allInsufficient = forecasts.isNotEmpty() &&
                        forecasts.all { it.status == "insufficient_data" || it.status == "infinite" }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        forecasts = forecasts,
                        error = null,
                        allItemsInsufficientData = allInsufficient
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exceptionOrNull()?.message
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForecastScreen(
    viewModel: ForecastViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(stringResource(R.string.screen_forecast)) })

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
                    Text(uiState.error ?: stringResource(R.string.error_unknown), color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.loadForecast() }) { Text(stringResource(R.string.error_retry)) }
                }
            }
            uiState.forecasts.isEmpty() && !uiState.allItemsInsufficientData -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text(stringResource(R.string.screen_empty)) }
            uiState.allItemsInsufficientData -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(R.string.forecast_insufficient_data),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.forecast_insufficient_data_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.forecasts) { forecast ->
                    ForecastItemCard(forecast = forecast)
                }
            }
        }
    }
}

@Composable
fun ForecastItemCard(forecast: ForecastItem) {
    val (color, statusText) = when (forecast.status) {
        "critical" -> CriticalRed to stringResource(R.string.forecast_status_critical)
        "warning" -> WarningOrange to stringResource(R.string.forecast_status_warning)
        "normal" -> NormalGreen to stringResource(R.string.forecast_status_normal)
        "insufficient_data" -> Color.Gray to stringResource(R.string.forecast_status_insufficient_data)
        "infinite" -> Color.Gray to stringResource(R.string.forecast_status_infinite)
        else -> Color.Gray to forecast.status
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status indicator
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color, shape = MaterialTheme.shapes.small)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = forecast.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = forecast.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.forecast_daily_consume, forecast.avgDailyConsume.toString()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                when (forecast.status) {
                    "insufficient_data", "infinite" -> {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = color
                        )
                    }
                    else -> {
                        Text(
                            text = "${forecast.daysUntilEmpty} 天",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                        forecast.estimatedEmptyDate?.let {
                            Text(
                                text = stringResource(R.string.forecast_est_empty, it),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.forecast_remaining, forecast.currentQty.toInt()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
