package com.sys32.jim

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.provider.Settings
import android.widget.ImageView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/** The one page layout: same margins and rhythm on every screen. */
@Composable
fun Page(modifier: Modifier = Modifier, content: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun Panel(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    val color = MaterialTheme.colorScheme.surfaceContainer
    val body: @Composable () -> Unit = {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
    if (onClick == null) {
        Surface(modifier.fillMaxWidth(), shape = shape, color = color, content = body)
    } else {
        Surface(onClick, modifier.fillMaxWidth(), shape = shape, color = color, content = body)
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleMedium)
}

@Composable
fun Muted(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Chips(
    options: List<String>,
    selected: (String) -> Boolean,
    onClick: (String) -> Unit,
    enabled: (String) -> Boolean = { true },
    label: (String) -> String = { it },
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(
                selected = selected(option),
                enabled = enabled(option),
                onClick = { onClick(option) },
                label = { Text(label(option)) },
            )
        }
    }
}

@Composable
fun ConfirmDialog(title: String, message: String, action: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = { onDismiss(); onConfirm() }) { Text(action) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** Looping demo from bundled assets; a still image when system animations are off. */
@Composable
fun ExerciseDemo(exercise: Exercise, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(16.dp)),
            factory = { context -> ImageView(context).apply { scaleType = ImageView.ScaleType.FIT_CENTER } },
            update = { view ->
                if (view.tag != exercise.id) {
                    view.tag = exercise.id
                    view.contentDescription = "Demonstration: ${exercise.name}"
                    loadDemo(view, exercise.id)
                }
            },
        )
        Muted("Animation by OpenReps • CC BY 4.0")
    }
}

private fun loadDemo(view: ImageView, id: String) {
    val context = view.context
    val still = Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    view.setBackgroundColor(android.graphics.Color.TRANSPARENT)
    val animated = !still && Build.VERSION.SDK_INT >= 28 && runCatching {
        val source = ImageDecoder.createSource(context.assets, "media/$id.webp")
        val drawable = ImageDecoder.decodeDrawable(source)
        view.setImageDrawable(drawable)
        (drawable as? AnimatedImageDrawable)?.apply {
            repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
            start()
        }
    }.isSuccess
    if (animated) return
    runCatching {
        context.assets.open("media/$id.png").use { view.setImageBitmap(BitmapFactory.decodeStream(it)) }
    }.onFailure {
        view.setImageDrawable(null)
        view.contentDescription = "Demonstration unavailable"
    }
}
