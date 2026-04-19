package com.homestock.feature.settings.ui.screens.log

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homestock.feature.settings.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

data class LogEntry(
    val timestamp: Long,
    val level: String,
    val tag: String,
    val message: String
) {
    val formattedTime: String
        get() = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date(timestamp))
}

object LogStore {
    private val MAX_SIZE = 500
    private val entries = CopyOnWriteArrayList<LogEntry>()

    fun append(level: String, tag: String, message: String) {
        entries.add(LogEntry(System.currentTimeMillis(), level, tag, message))
        if (entries.size > MAX_SIZE) {
            entries.removeAt(0)
        }
    }

    fun d(tag: String, message: String) = append("DEBUG", tag, message)
    fun i(tag: String, message: String) = append("INFO", tag, message)
    fun w(tag: String, message: String) = append("WARN", tag, message)
    fun e(tag: String, message: String) = append("ERROR", tag, message)

    fun getAll(): List<LogEntry> = entries.toList()

    fun clear() = entries.clear()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogScreen(onBack: () -> Unit) {
    var logs by remember { mutableStateOf(LogStore.getAll()) }
    var selectedLevel by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val levels = listOf("DEBUG", "INFO", "WARN", "ERROR")

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.settings_log)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            },
            actions = {
                IconButton(onClick = {
                    logs = LogStore.getAll()
                }) {
                    Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.log_refresh))
                }
                IconButton(onClick = {
                    LogStore.clear()
                    logs = emptyList()
                }) {
                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.log_clear))
                }
            }
        )

        // Level filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedLevel == null,
                onClick = { selectedLevel = null },
                label = { Text("ALL") }
            )
            levels.forEach { level ->
                FilterChip(
                    selected = selectedLevel == level,
                    onClick = { selectedLevel = if (selectedLevel == level) null else level },
                    label = { Text(level) }
                )
            }
        }

        val filteredLogs = if (selectedLevel != null) logs.filter { it.level == selectedLevel } else logs

        if (filteredLogs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.log_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(filteredLogs, key = { "${it.timestamp}_${it.tag}_${it.message}" }) { entry ->
                    LogEntryRow(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun LogEntryRow(entry: LogEntry) {
    val bgColor = when (entry.level) {
        "ERROR" -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
        "WARN" -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
        "INFO" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
        else -> MaterialTheme.colorScheme.surface
    }

    val levelColor = when (entry.level) {
        "ERROR" -> MaterialTheme.colorScheme.error
        "WARN" -> MaterialTheme.colorScheme.tertiary
        "INFO" -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = bgColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = entry.formattedTime,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(90.dp)
            )
            Text(
                text = entry.level,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = levelColor,
                modifier = Modifier.width(48.dp)
            )
            Text(
                text = entry.tag,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.width(100.dp)
            )
            Text(
                text = entry.message,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
