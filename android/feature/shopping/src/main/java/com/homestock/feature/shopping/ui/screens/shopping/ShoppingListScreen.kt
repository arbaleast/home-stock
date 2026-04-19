package com.homestock.feature.shopping.ui.screens.shopping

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
import com.homestock.feature.shopping.R
import com.homestock.data.model.ShoppingItem
import com.homestock.data.repository.HomeStockRepository
import com.homestock.ui.theme.CriticalRed
import com.homestock.ui.theme.NormalGreen
import com.homestock.ui.theme.WarningOrange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ShoppingUiState(
    val items: List<ShoppingItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val daysFilter: Int = 30
)

@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    private val repository: HomeStockRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ShoppingUiState())
    val uiState: StateFlow<ShoppingUiState> = _uiState

    init { load() }

    fun load(days: Int = 30) {
        _uiState.value = _uiState.value.copy(daysFilter = days, isLoading = true, error = null)
        viewModelScope.launch {
            repository.getShoppingList(days).fold(
                onSuccess = { resp ->
                    _uiState.value = _uiState.value.copy(isLoading = false, items = resp.shoppingList, error = null)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    onNavigateBack: () -> Unit,
    viewModel: ShoppingListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedPriority by remember { mutableStateOf<String?>(null) }

    val filtered = if (selectedPriority != null) uiState.items.filter { it.priority == selectedPriority } else uiState.items
    val priorityHigh = uiState.items.count { it.priority == "high" }
    val priorityMed = uiState.items.count { it.priority == "medium" }
    val priorityLow = uiState.items.count { it.priority == "low" }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.screen_shopping_list)) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Text("\u2190") } },
            actions = {
                TextButton(onClick = { viewModel.load(uiState.daysFilter) }) { Text(stringResource(R.string.refresh)) }
            }
        )

        // Priority filter chips
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedPriority == null,
                onClick = { selectedPriority = null },
                label = { Text("\u5168\u90e8 (${uiState.items.size})") }
            )
            FilterChip(
                selected = selectedPriority == "high",
                onClick = { selectedPriority = if (selectedPriority == "high") null else "high" },
                label = { Text("\u7d27\u6025 ($priorityHigh)") }
            )
            FilterChip(
                selected = selectedPriority == "medium",
                onClick = { selectedPriority = if (selectedPriority == "medium") null else "medium" },
                label = { Text("\u666e\u901a ($priorityMed)") }
            )
            FilterChip(
                selected = selectedPriority == "low",
                onClick = { selectedPriority = if (selectedPriority == "low") null else "low" },
                label = { Text("\u4f4e ($priorityLow)") }
            )
        }

        when {
            uiState.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            uiState.error != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(uiState.error ?: "", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.load(uiState.daysFilter) }) { Text(stringResource(R.string.error_retry)) }
                }
            }
            filtered.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.shopping_empty)) }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered) { item -> ShoppingItemCard(item) }
            }
        }
    }
}

@Composable
fun ShoppingItemCard(item: ShoppingItem) {
    val priorityColor = when (item.priority) {
        "high" -> CriticalRed
        "medium" -> WarningOrange
        else -> NormalGreen
    }
    val priorityLabel = when (item.priority) {
        "high" -> stringResource(R.string.shopping_priority_high)
        "medium" -> stringResource(R.string.shopping_priority_medium)
        else -> stringResource(R.string.shopping_priority_low)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(priorityColor, RoundedCornerShape(4.dp)))
                Spacer(Modifier.width(8.dp))
                Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                AssistChip(
                    onClick = {},
                    label = { Text(priorityLabel, style = MaterialTheme.typography.labelSmall) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = priorityColor.copy(alpha = 0.15f), labelColor = priorityColor),
                    modifier = Modifier.height(24.dp)
                )
            }

            Spacer(Modifier.height(4.dp))
            Text(item.categoryName, style = MaterialTheme.typography.bodySmall, color = Color.Gray)

            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(stringResource(R.string.shopping_stock, item.currentQty, item.unit), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text(stringResource(R.string.shopping_recommend, item.recommendedQty, item.unit), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = priorityColor)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("\u7ea7${item.daysUntilEmpty}\u5929", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = priorityColor)
                    Text(stringResource(R.string.shopping_days_left, item.daysUntilEmpty), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }
        }
    }
}
