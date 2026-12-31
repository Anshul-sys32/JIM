package com.sys32.jim

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlinx.coroutines.delay

private const val REST_MILLIS = 90_000L

fun formatWeight(weight: Double): String =
    if (weight % 1.0 == 0.0) weight.toInt().toString() else weight.toString()

fun formatSet(set: LoggedSet): String {
    val unit = if (TrainingData.catalog.any { it.id == set.exerciseId && it.timed }) "sec" else "reps"
    return if (set.weight > 0) "${set.reps} $unit × ${formatWeight(set.weight)} kg" else "${set.reps} $unit"
}

@Composable
fun WorkoutScreen(
    session: Session,
    logs: List<WorkoutLog>,
    onChange: (Session?) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val exercise = session.plan[session.index]
    val done = session.sets.filter { it.exerciseId == exercise.id }
    // Start from the last set of this session, else the progression suggestion.
    val suggestion = remember(exercise.id) { Planner.suggest(exercise, logs) }
    var reps by remember(exercise.id) { mutableStateOf((done.lastOrNull()?.reps ?: suggestion.reps).toString()) }
    var weight by remember(exercise.id) { mutableStateOf(formatWeight(done.lastOrNull()?.weight ?: suggestion.weight)) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var confirmExit by remember { mutableStateOf(false) }
    val view = LocalView.current

    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    // Counts against a fixed end time, so it stays right after leaving the app.
    LaunchedEffect(session.restEndsAt) {
        val wasResting = session.restEndsAt > System.currentTimeMillis()
        do {
            now = System.currentTimeMillis()
            delay(250)
        } while (now < session.restEndsAt)
        if (wasResting) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
    BackHandler { confirmExit = true }

    val rest = ((session.restEndsAt - now + 999) / 1000).coerceAtLeast(0)
    val parsedReps = reps.toIntOrNull()?.takeIf { it > 0 }
    val parsedWeight = if (weight.isBlank()) 0.0 else weight.replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0 }

    Page(modifier) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Muted("Exercise ${session.index + 1} of ${session.plan.size}", Modifier.weight(1f))
                TextButton(onClick = { confirmExit = true }) { Text("Finish") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                session.plan.forEachIndexed { i, item ->
                    val complete = session.sets.count { it.exerciseId == item.id } >= item.sets
                    LinearProgressIndicator(
                        progress = { if (complete || i == session.index) 1f else 0f },
                        modifier = Modifier.weight(1f).height(4.dp).clip(CircleShape),
                        drawStopIndicator = {},
                    )
                }
            }
        }
        item {
            Text(exercise.name, style = MaterialTheme.typography.headlineMedium)
            Muted("${exercise.sets} × ${exercise.reps}${if (exercise.timed) " sec" else ""} · ${exercise.cues}")
        }
        item { ExerciseDemo(exercise, Modifier.fillMaxWidth()) }
        if (rest > 0) {
            item {
                Panel {
                    Text(
                        String.format(Locale.US, "Rest %d:%02d", rest / 60, rest % 60),
                        Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.displaySmall,
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        TextButton(onClick = { onChange(session.copy(restEndsAt = session.restEndsAt + 15_000)) }) { Text("+15 sec") }
                        TextButton(onClick = { onChange(session.copy(restEndsAt = 0)) }) { Text("Skip") }
                    }
                }
            }
        }
        item {
            Panel {
                Text("Set ${done.size + 1}", style = MaterialTheme.typography.titleMedium)
                Stepper(if (exercise.timed) "Seconds" else "Reps", reps, { reps = it }, KeyboardType.Number) { direction ->
                    val step = if (exercise.timed) 5 else 1
                    reps = ((reps.toIntOrNull() ?: 0) + direction * step).coerceAtLeast(1).toString()
                }
                Stepper("Weight (kg)", weight, { weight = it }, KeyboardType.Decimal) { direction ->
                    weight = formatWeight(((parsedWeight ?: 0.0) + direction * 2.5).coerceAtLeast(0.0))
                }
                Button(
                    enabled = parsedReps != null && parsedWeight != null,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    onClick = {
                        val set = LoggedSet(exercise.id, exercise.name, done.size + 1, parsedReps!!, parsedWeight!!)
                        onChange(session.copy(sets = session.sets + set, restEndsAt = System.currentTimeMillis() + REST_MILLIS))
                    },
                ) { Text("Log set") }
            }
        }
        if (done.isNotEmpty()) {
            item {
                Panel {
                    done.forEach { Text("Set ${it.set}   ${formatSet(it)}") }
                    TextButton(onClick = { onChange(session.copy(sets = session.sets - done.last(), restEndsAt = 0)) }) {
                        Text("Undo last set")
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onChange(session.copy(index = session.index - 1)) },
                    enabled = session.index > 0,
                    modifier = Modifier.weight(1f),
                ) { Text("Previous") }
                FilledTonalButton(
                    onClick = {
                        if (session.index == session.plan.lastIndex) confirmExit = true
                        else onChange(session.copy(index = session.index + 1))
                    },
                    modifier = Modifier.weight(1f),
                ) { Text(if (session.index == session.plan.lastIndex) "Finish" else "Next") }
            }
        }
        item { Muted("Stop if you feel pain.") }
    }

    if (confirmExit) {
        val empty = session.sets.isEmpty()
        ConfirmDialog(
            title = if (empty) "Discard workout?" else "Finish workout?",
            message = if (empty) "No sets are logged, so nothing will be saved." else "${session.sets.size} sets will be saved.",
            action = if (empty) "Discard" else "Finish",
            onConfirm = onFinish,
            onDismiss = { confirmExit = false },
        )
    }
}

@Composable
private fun Stepper(
    label: String,
    value: String,
    onValue: (String) -> Unit,
    keyboard: KeyboardType,
    onStep: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalIconButton(onClick = { onStep(-1) }) { Icon(Icons.Rounded.Remove, contentDescription = "Less $label") }
        OutlinedTextField(
            value = value,
            onValueChange = onValue,
            label = { Text(label) },
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        FilledTonalIconButton(onClick = { onStep(1) }) { Icon(Icons.Rounded.Add, contentDescription = "More $label") }
    }
}
