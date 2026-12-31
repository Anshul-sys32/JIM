package com.sys32.jim

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = TrainingStore(applicationContext)
        setContent { JimApp(store, ::styleSystemBars) }
    }

    private fun styleSystemBars(dark: Boolean) {
        val style = if (dark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}

private enum class Tab { Today, Exercises, History }

@Composable
private fun JimApp(store: TrainingStore, styleSystemBars: (Boolean) -> Unit) {
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    var paletteId by remember { mutableStateOf(store.theme) }
    var plan by remember { mutableStateOf(store.loadPlan()) }
    var logs by remember { mutableStateOf(store.loadLogs()) }
    var session by remember { mutableStateOf(store.loadSession()) }
    var detail by remember { mutableStateOf<Exercise?>(null) }
    var bodyOpen by rememberSaveable { mutableStateOf(false) }
    val palette = JimPalettes.firstOrNull { it.id == paletteId } ?: JimPalettes.first()

    LaunchedEffect(palette.dark) { styleSystemBars(palette.dark) }

    fun updatePlan(next: List<Exercise>) {
        plan = next
        store.savePlan(next)
    }
    fun updateSession(next: Session?) {
        session = next
        store.saveSession(next)
    }
    fun updateLogs(next: List<WorkoutLog>) {
        logs = next
        store.saveLogs(next)
    }
    fun finish() {
        val current = session ?: return
        if (current.sets.isNotEmpty()) {
            val now = System.currentTimeMillis()
            val minutes = ((now - current.started) / 60_000).toInt().coerceAtLeast(1)
            val muscles = current.sets.mapNotNull { set -> current.plan.firstOrNull { it.id == set.exerciseId }?.muscle }
            val title = muscles.distinct().take(3).joinToString(" · ").ifEmpty { "Workout" }
            updateLogs(listOf(WorkoutLog(now, title, minutes, current.sets)) + logs)
            tab = Tab.History
        }
        updateSession(null)
    }

    BackHandler(enabled = session == null && tab != Tab.Today) { tab = Tab.Today }

    BackHandler(enabled = session == null && bodyOpen) { bodyOpen = false }

    JimTheme(palette) {
        Scaffold(
            bottomBar = {
                // Hidden during a workout so the session has the whole screen.
                if (session == null && !bodyOpen) {
                    NavigationBar {
                        Tab.entries.forEach { item ->
                            NavigationBarItem(
                                selected = tab == item,
                                onClick = { tab = item },
                                label = { Text(item.name) },
                                icon = {
                                    Icon(
                                        when (item) {
                                            Tab.Today -> Icons.Rounded.Bolt
                                            Tab.Exercises -> Icons.Rounded.FitnessCenter
                                            Tab.History -> Icons.Rounded.Insights
                                        },
                                        contentDescription = null,
                                    )
                                },
                            )
                        }
                    }
                }
            },
        ) { padding ->
            val modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding()
            val current = session
            if (current != null) {
                WorkoutScreen(current, logs, ::updateSession, ::finish, modifier)
            } else if (bodyOpen) {
                BodyScreen(onClose = { bodyOpen = false }, onExercise = { detail = it }, modifier = modifier)
            } else {
                when (tab) {
                    Tab.Today -> TodayScreen(
                        store, plan, logs, paletteId,
                        onPalette = { paletteId = it; store.theme = it },
                        onPlan = ::updatePlan,
                        onSelect = { detail = it },
                        onBody = { bodyOpen = true },
                        onStart = { updateSession(Session(plan, System.currentTimeMillis())) },
                        modifier = modifier,
                    )
                    Tab.Exercises -> ExercisesScreen({ detail = it }, modifier)
                    Tab.History -> HistoryScreen(logs, onDelete = { updateLogs(logs - it) }, modifier = modifier)
                }
            }
        }
        detail?.let { exercise ->
            val inPlan = plan.any { it.id == exercise.id }
            ExerciseSheet(
                exercise = exercise,
                inPlan = inPlan,
                onToggle = {
                    updatePlan(
                        if (inPlan) plan.filterNot { it.id == exercise.id }
                        else plan + Planner.prescribe(exercise, store.goal, store.level),
                    )
                    detail = null
                },
                onDismiss = { detail = null },
            )
        }
    }
}
