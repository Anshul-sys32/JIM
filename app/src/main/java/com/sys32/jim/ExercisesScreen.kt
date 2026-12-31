package com.sys32.jim

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ExercisesScreen(onSelect: (Exercise) -> Unit, modifier: Modifier = Modifier) {
    var search by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf("All") }
    val results = TrainingData.catalog.filter {
        (group == "All" || it.muscle in Planner.groups[group].orEmpty()) &&
            "${it.name} ${it.muscle} ${it.equipment}".contains(search.trim(), ignoreCase = true)
    }
    Page(modifier) {
        item { Text("Exercises", style = MaterialTheme.typography.headlineMedium) }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search name, muscle or equipment") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) { Icon(Icons.Rounded.Close, contentDescription = "Clear") }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
            )
        }
        item { Chips(listOf("All") + Planner.groups.keys, { it == group }, { group = it }) }
        items(results, key = { it.id }) { exercise ->
            Panel(onClick = { onSelect(exercise) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                        Muted("${exercise.muscle} · ${exercise.equipment}")
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }
        }
        if (results.isEmpty()) item { Muted("No matches. Try a muscle or equipment name.") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseSheet(exercise: Exercise, inPlan: Boolean, onToggle: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(exercise.name, style = MaterialTheme.typography.titleLarge)
            Muted("${exercise.muscle} · ${exercise.detail} · ${exercise.equipment}")
            ExerciseDemo(exercise, Modifier.fillMaxWidth())
            SectionTitle("How to")
            Text(exercise.instructions)
            SectionTitle("Form cues")
            Text(exercise.cues)
            SectionTitle("Avoid")
            Text(exercise.mistakes)
            Button(onClick = onToggle, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text(if (inPlan) "Remove from workout" else "Add to workout")
            }
        }
    }
}
