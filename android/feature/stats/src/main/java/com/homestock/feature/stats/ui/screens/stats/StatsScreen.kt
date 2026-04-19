package com.homestock.feature.stats.ui.screens.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homestock.feature.stats.R
import com.homestock.data.model.CategoryStatBreakdown
import com.homestock.data.model.MonthlyStat
import com.homestock.data.model.TopItemStat
import com.homestock.data.repository.HomeStockRepository
import com.homestock.ui.theme.CriticalRed
import com.homestock.ui.theme.NormalGreen
import com.homestock.ui.theme.WarningOrange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

data class StatsUiState(
    val monthly: List<MonthlyStat> = emptyList(),
    val categoryBreakdown: List<CategoryStatBreakdown> = emptyList(),
    val topItems: List<TopItemStat> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedMonths: Int = 6
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: HomeStockRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState

    init { load() }

    fun load(months: Int = 6) {
        _uiState.value = _uiState.value.copy(selectedMonths = months, isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val monthlyResp = repository.getMonthlyStats(months)
                val catResp = repository.getCategoryStats(months)
                val topResp = repository.getTopItems(months, 10)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    monthly = monthlyResp.getOrNull()?.series ?: emptyList(),
                    categoryBreakdown = catResp.getOrNull()?.breakdown ?: emptyList(),
                    topItems = topResp.getOrNull()?.top ?: emptyList(),
                    error = if (monthlyResp.isFailure && catResp.isFailure && topResp.isFailure)
                        (monthlyResp.exceptionOrNull() ?: catResp.exceptionOrNull() ?: topResp.exceptionOrNull())?.message
                        else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    onNavigateBack: () -> Unit,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.stats_monthly),
        stringResource(R.string.stats_category),
        stringResource(R.string.stats_top)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.screen_stats)) },
            navigationIcon = { IconButton(onClick = onNavigateBack) { Text("\u2190") } },
            actions = {
                var expanded by remember { mutableStateOf(false) }
                TextButton(onClick = { expanded = true }) {
                    Text("${uiState.selectedMonths}\u6708")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf(3, 6, 12).forEach { m ->
                        DropdownMenuItem(
                            text = { Text("${m}\u4e2a\u6708") },
                            onClick = { expanded = false; viewModel.load(m) }
                        )
                    }
                }
            }
        )

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
            }
        }

        when {
            uiState.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            uiState.error != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(uiState.error ?: "", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.load(uiState.selectedMonths) }) { Text(stringResource(R.string.error_retry)) }
                }
            }
            else -> when (selectedTab) {
                0 -> MonthlyChart(series = uiState.monthly)
                1 -> CategoryPie(breakdown = uiState.categoryBreakdown)
                2 -> TopItemsList(items = uiState.topItems)
                else -> {}
            }
        }
    }
}

@Composable
fun MonthlyChart(series: List<MonthlyStat>) {
    if (series.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.screen_empty)) }
        return
    }
    val consumedColor = CriticalRed
    val addedColor = NormalGreen
    val maxVal = (series.maxOfOrNull { maxOf(it.consumed, it.added) } ?: 1).toFloat().coerceAtLeast(1f)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp).background(consumedColor, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.stats_consumed), style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp).background(addedColor, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.stats_added), style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(8.dp))

        Canvas(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            val w = size.width
            val h = size.height - 30.dp.toPx()
            val stepX = if (series.size > 1) w / (series.size - 1) else w

            for (i in 0..4) {
                val y = h * (1 - i / 4f)
                drawLine(Color.Gray.copy(alpha = 0.3f), Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }

            val consumedPath = Path()
            series.forEachIndexed { i, s ->
                val x = i * stepX
                val y = h * (1 - s.consumed / maxVal)
                if (i == 0) consumedPath.moveTo(x, y) else consumedPath.lineTo(x, y)
            }
            drawPath(consumedPath, consumedColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

            val addedPath = Path()
            series.forEachIndexed { i, s ->
                val x = i * stepX
                val y = h * (1 - s.added / maxVal)
                if (i == 0) addedPath.moveTo(x, y) else addedPath.lineTo(x, y)
            }
            drawPath(addedPath, addedColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

            series.forEachIndexed { i, s ->
                val x = i * stepX
                drawCircle(consumedColor, radius = 4.dp.toPx(), center = Offset(x, h * (1 - s.consumed / maxVal)))
                drawCircle(addedColor, radius = 4.dp.toPx(), center = Offset(x, h * (1 - s.added / maxVal)))
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            series.forEach { s -> Text(s.month.takeLast(5), style = MaterialTheme.typography.labelSmall, color = Color.Gray) }
        }
    }
}

@Composable
fun CategoryPie(breakdown: List<CategoryStatBreakdown>) {
    if (breakdown.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.screen_empty)) }
        return
    }
    val total = breakdown.sumOf { it.consumed }.toFloat().coerceAtLeast(1f)
    val colors = listOf(NormalGreen, WarningOrange, CriticalRed, Color(0xFF1976D2), Color(0xFF7B1FA2), Color(0xFF00796B), Color(0xFFE64A19), Color(0xFF5D4037))

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(200.dp)) {
            var startAngle = -90f
            breakdown.forEachIndexed { i, b ->
                val sweep = ((b.consumed / total) * 360f).toFloat()
                drawArc(colors[i % colors.size], startAngle, sweep, useCenter = true, size = Size(size.width, size.height))
                startAngle += sweep
            }
        }

        Spacer(Modifier.height(16.dp))
        breakdown.forEachIndexed { i, b ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp).background(colors[i % colors.size], RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(8.dp))
                Text(b.categoryName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text("${(b.consumed / total * 100).roundToInt()}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text("  ${b.consumed.roundToInt()}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}

@Composable
fun TopItemsList(items: List<TopItemStat>) {
    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.screen_empty)) }
        return
    }
    val medalColors = listOf(Color(0xFFFFD700), Color(0xFFC0C0C0), Color(0xFFCD7F32), Color.Gray, Color.Gray)
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(items) { idx, item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("#${idx + 1}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = medalColors[idx.coerceAtMost(4)], modifier = Modifier.width(32.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(item.categoryName, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${item.totalConsumed.roundToInt()}${item.unit}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CriticalRed)
                        Text(stringResource(R.string.stats_consumed), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                }
            }
        }
    }
}
