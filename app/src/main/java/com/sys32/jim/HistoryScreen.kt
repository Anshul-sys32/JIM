package com.sys32.jim

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(logs: List<WorkoutLog>, onDelete: (WorkoutLog) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf<Long?>(null) }
    var deleting by remember { mutableStateOf<WorkoutLog?>(null) }
    val dates = remember { SimpleDateFormat("EEE, d MMM", Locale.getDefault()) }

    Page(modifier) {
        item { Text("History", style = MaterialTheme.typography.headlineMedium) }
        if (logs.isEmpty()) {
            item { Muted("Finish a workout and it will show up here.") }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Stat("Workouts", logs.size.toString(), Modifier.weight(1f))
                    Stat("Sets", logs.sumOf { it.sets.size }.toString(), Modifier.weight(1f))
                    Stat("Volume kg", logs.sumOf { it.volume }.toLong().toString(), Modifier.weight(1f))
                }
            }
        }
        items(logs, key = { it.date }) { log ->
            Panel(onClick = { expanded = if (expanded == log.date) null else log.date }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(log.title, style = MaterialTheme.typography.titleMedium)
                        Muted("${dates.format(Date(log.date))} · ${log.sets.size} sets · ${log.duration} min")
                    }
                    if (expanded == log.date) {
                        IconButton(onClick = { deleting = log }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete workout")
                        }
                    }
                }
                if (expanded == log.date) {
                    log.sets.groupBy { it.exerciseName }.forEach { (name, sets) ->
                        Text(name, style = MaterialTheme.typography.titleSmall)
                        Muted(sets.joinToString("\n") { formatSet(it) })
                    }
                }
            }
        }
    }

    deleting?.let { log ->
        ConfirmDialog(
            title = "Delete workout?",
            message = "This removes it from your history for good.",
            action = "Delete",
            onConfirm = { onDelete(log) },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) {
    Panel(modifier) {
        Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1)
        Muted(label)
    }
}
