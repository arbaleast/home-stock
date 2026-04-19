package com.homestock.feature.inventory.ui.screens.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homestock.feature.inventory.R
import com.homestock.data.local.ItemWithInventoryEntity
import com.homestock.data.model.ItemWithInventory
import com.homestock.data.repository.HomeStockRepository
import com.homestock.ui.theme.CriticalRed
import com.homestock.ui.theme.WarningOrange
import com.homestock.ui.theme.NormalGreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InventoryUiState(
    val items: List<ItemWithInventory> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val lowStockOnly: Boolean = false,
    val selectedCategoryId: Long? = null,
    val searchQuery: String = ""
)

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val repository: HomeStockRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState

    init {
        loadInventory()
    }

    fun loadInventory() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val state = _uiState.value
            val flow: Flow<List<ItemWithInventoryEntity>> = when {
                state.lowStockOnly -> repository.getLowStock()
                state.selectedCategoryId != null -> repository.getInventoryByCategory(state.selectedCategoryId)
                else -> repository.getInventory()
            }
            flow.collect { entities ->
                val items: List<ItemWithInventory> = entities.map { e ->
                    ItemWithInventory(
                        id = e.item.id,
                        barcode = e.item.barcode,
                        name = e.item.name,
                        brand = e.item.brand,
                        categoryId = e.item.categoryId,
                        unit = e.item.unit,
                        threshold = e.item.threshold,
                        createdAt = e.item.createdAt,
                        updatedAt = e.item.updatedAt,
                        categoryName = e.categoryName,
                        quantity = e.quantity,
                        lowStock = e.lowStock
                    )
                }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    items = items,
                    error = null
                )
            }
        }
    }

    fun toggleLowStock() {
        _uiState.value = _uiState.value.copy(lowStockOnly = !_uiState.value.lowStockOnly)
        loadInventory()
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    onNavigateToHistory: () -> Unit = {},
    viewModel: InventoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Auto-refresh on resume (e.g., after scanning from another tab)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadInventory()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val lowStockCount = uiState.items.count { it.lowStock }
    val filteredItems = if (uiState.searchQuery.isBlank()) {
        uiState.items
    } else {
        uiState.items.filter {
            it.name.contains(uiState.searchQuery, ignoreCase = true) ||
            it.barcode.contains(uiState.searchQuery)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.screen_inventory)) },
            actions = {
                IconButton(onClick = onNavigateToHistory) {
                    Icon(Icons.Default.History, contentDescription = stringResource(R.string.nav_history))
                }
                IconButton(onClick = { viewModel.loadInventory() }) {
                    Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                }
                FilterChip(
                    onClick = { viewModel.toggleLowStock() },
                    label = { Text(stringResource(R.string.inventory_low_stock_only)) },
                    selected = uiState.lowStockOnly
                )
            }
        )

        // Search bar
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            placeholder = { Text(stringResource(R.string.inventory_search_hint)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear))
                    }
                }
            },
            singleLine = true
        )

        // Low stock alert banner
        if (lowStockCount > 0 && !uiState.lowStockOnly) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                color = WarningOrange.copy(alpha = 0.15f),
                shape = MaterialTheme.shapes.small
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = WarningOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.inventory_low_stock_count, lowStockCount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarningOrange
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(
                        onClick = { viewModel.toggleLowStock() },
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(stringResource(R.string.view), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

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
                    Text(uiState.error ?: "未知错误", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.loadInventory() }) { Text("重试") }
                }
            }
            filteredItems.isEmpty() -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (uiState.searchQuery.isNotEmpty()) "未找到匹配商品" else "暂无数据",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredItems) { item ->
                    InventoryItemCard(item = item)
                }
            }
        }
    }
}

@Composable
fun InventoryItemCard(item: ItemWithInventory) {
    val indicatorColor = when {
        item.quantity <= 0 -> CriticalRed
        item.lowStock -> WarningOrange
        else -> NormalGreen
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (item.lowStock)
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.surface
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
                    .background(indicatorColor, shape = MaterialTheme.shapes.small)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val brand = item.brand
                if (!brand.isNullOrEmpty()) {
                    Text(
                        text = brand,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = item.categoryName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${item.quantity.toInt()} ${item.unit}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = indicatorColor
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.lowStock) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = "低库存",
                            tint = WarningOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = "阈值: ${item.threshold}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}