package com.sys32.jim

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val modeNames = mapOf("GYM" to "Gym", "HOME" to "Home", "CALISTHENICS" to "Calisthenics")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    store: TrainingStore,
    plan: List<Exercise>,
    logs: List<WorkoutLog>,
    paletteId: String,
    onPalette: (String) -> Unit,
    onPlan: (List<Exercise>) -> Unit,
    onSelect: (Exercise) -> Unit,
    onBody: () -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by remember { mutableStateOf(store.mode) }
    var goal by remember { mutableStateOf(store.goal) }
    var level by remember { mutableStateOf(store.level) }
    var days by remember { mutableIntStateOf(store.days) }
    var duration by remember { mutableIntStateOf(store.duration) }
    var targets by remember { mutableStateOf(emptySet<String>()) }
    var settingsOpen by remember { mutableStateOf(false) }

    val weekAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
    val week = logs.filter { it.date >= weekAgo }

    fun generate() {
        val usable = targets.filter { Planner.available(mode, it, level).isNotEmpty() }.toSet()
        onPlan(Planner.plan(mode, goal, level, usable, duration))
    }

    Page(modifier) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Muted(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()))
                    Text("Today", style = MaterialTheme.typography.headlineMedium)
                }
                IconButton(onClick = { settingsOpen = true }) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                }
            }
        }
        item {
            Panel {
                Row {
                    Text("Last 7 days", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text("${week.size} of $days workouts", color = MaterialTheme.colorScheme.primary)
                }
                LinearProgressIndicator(
                    progress = { (week.size / days.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    drawStopIndicator = {},
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Planner.setsPerGroup(week).forEach { (group, sets) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier.size(10.dp).clip(CircleShape).background(
                                    if (sets > 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                ),
                            )
                            Muted(group)
                        }
                    }
                }
            }
        }
        item {
            Panel(onClick = onBody) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Accessibility, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("3D muscle map", style = MaterialTheme.typography.titleMedium)
                        Muted("Tap a muscle to see how to train it")
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }
        }
        item { SectionTitle("Build a workout") }
        item {
            Panel {
                Chips(modeNames.keys.toList(), { it == mode }, { mode = it; store.mode = it }, label = { modeNames.getValue(it) })
                Muted("Focus (none selected = full body)")
                Chips(
                    Planner.groups.keys.toList(),
                    selected = { it in targets && Planner.available(mode, it, level).isNotEmpty() },
                    onClick = { targets = if (it in targets) targets - it else targets + it },
                    enabled = { Planner.available(mode, it, level).isNotEmpty() },
                )
                Muted("Time")
                Chips(listOf("30", "45", "60"), { Planner.exerciseCount(it.toInt()) == Planner.exerciseCount(duration) }, {
                    duration = it.toInt()
                    store.duration = duration
                }, label = { "$it min" })
                FilledTonalButton(onClick = ::generate, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (plan.isEmpty()) "Create workout" else "Create a new one")
                }
            }
        }
        if (plan.isNotEmpty()) {
            item { SectionTitle("Your workout · ${plan.size} exercises") }
            item {
                Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Start workout")
                }
            }
            itemsIndexed(plan, key = { _, it -> it.id }) { index, exercise ->
                val swap = Planner.alternative(exercise, plan, mode, level)
                Panel(onClick = { onSelect(exercise) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                            Muted("${exercise.muscle} · ${exercise.sets} × ${exercise.reps}${if (exercise.timed) " sec" else ""}")
                        }
                        if (swap != null) {
                            IconButton(onClick = { onPlan(plan.toMutableList().also { it[index] = swap }) }) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap ${exercise.name}")
                            }
                        }
                        IconButton(onClick = { onPlan(plan - exercise) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove ${exercise.name}")
                        }
                    }
                }
            }
        }
    }

    if (settingsOpen) {
        ModalBottomSheet(onDismissRequest = { settingsOpen = false }) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SectionTitle("Goal")
                Chips(listOf("Hypertrophy", "Strength", "Endurance"), { it == goal }, { goal = it; store.goal = it })
                SectionTitle("Experience")
                Chips(listOf("Beginner", "Intermediate", "Advanced"), { it == level }, { level = it; store.level = it })
                SectionTitle("Workouts per week")
                Chips((2..6).map { it.toString() }, { it.toInt() == days }, { days = it.toInt(); store.days = days })
                SectionTitle("Theme")
                Chips(JimPalettes.map { it.id }, { it == paletteId }, onPalette, label = { id -> JimPalettes.first { it.id == id }.name })
                Muted("Goal and experience apply to the next workout you create.")
            }
        }
    }
}
