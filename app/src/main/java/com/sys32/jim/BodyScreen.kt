package com.sys32.jim

import android.annotation.SuppressLint
import android.content.Context
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.io.ByteArrayInputStream

private const val ORIGIN = "https://jim.local/"
private val assetTypes = mapOf("index.html" to "text/html", "viewer.js" to "text/javascript", "body.bin" to "application/octet-stream")

@Composable
fun BodyScreen(onClose: () -> Unit, onExercise: (Exercise) -> Unit, modifier: Modifier = Modifier) {
    var selected by rememberSaveable { mutableStateOf("") }
    var back by rememberSaveable { mutableStateOf(false) }
    var listOpen by remember { mutableStateOf(false) }
    var ready by remember { mutableStateOf(false) }
    var web by remember { mutableStateOf<WebView?>(null) }
    val background = hex(MaterialTheme.colorScheme.background)
    val accent = hex(MaterialTheme.colorScheme.primary)
    val muscle = Anatomy.find(selected)

    // Restores the view after rotation and follows theme changes.
    LaunchedEffect(ready, background, accent) {
        if (ready) web?.evaluateJavascript("jim.theme('$background','$accent');jim.face($back);jim.select('$selected')", null)
    }
    fun show(key: String) {
        selected = key
        web?.evaluateJavascript("jim.select('$key')", null)
    }

    Column(modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back") }
            Text("Muscle map", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = {
                back = !back
                web?.evaluateJavascript("jim.face($back)", null)
            }) { Text(if (back) "Show front" else "Show back") }
            IconButton(onClick = { listOpen = true }) { Icon(Icons.Rounded.List, contentDescription = "All muscles") }
        }
        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(3f).clipToBounds(),
            factory = { context ->
                bodyView(context, onPick = { selected = it }, onReady = { ready = true }).also { web = it }
            },
            onRelease = { it.destroy() },
        )
        LazyColumn(
            Modifier.fillMaxWidth().weight(2f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (muscle == null) {
                item {
                    Text("Tap a muscle", style = MaterialTheme.typography.titleMedium)
                    Muted("Drag to rotate. Pinch to zoom and move.")
                }
            } else {
                item(key = "title-${muscle.key}") {
                    Text(muscle.name, style = MaterialTheme.typography.titleLarge)
                    Muted(muscle.role)
                }
                items(muscle.exercises, key = { "${muscle.key}-${it.id}" }) { exercise ->
                    Panel(onClick = { onExercise(exercise) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                                Muted(exercise.equipment)
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                        }
                    }
                }
            }
            item { Muted("Anatomy: BodyParts3D © Database Center for Life Science • CC BY-SA 2.1 JP") }
        }
    }

    if (listOpen) {
        @OptIn(ExperimentalMaterial3Api::class)
        ModalBottomSheet(onDismissRequest = { listOpen = false }) {
            LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
                items(Anatomy.muscles.sortedBy { it.name }) {
                    TextButton(
                        onClick = { show(it.key); listOpen = false },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    ) { Text(it.name, Modifier.fillMaxWidth()) }
                }
            }
        }
    }
}

private fun hex(color: Color) = "#%06X".format(color.toArgb() and 0xFFFFFF)

/** A WebView that can only read the bundled body viewer; it never touches the network. */
@SuppressLint("SetJavaScriptEnabled")
private fun bodyView(context: Context, onPick: (String) -> Unit, onReady: () -> Unit): WebView =
    WebView(context).apply {
        // Without this the page's height is zero inside Compose and nothing is drawn.
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        settings.javaScriptEnabled = true
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        setBackgroundColor(android.graphics.Color.TRANSPARENT)
        val view = this
        addJavascriptInterface(
            object {
                // Called off the main thread.
                @JavascriptInterface
                fun onPick(key: String) { view.post { onPick(key) } }

                @JavascriptInterface
                fun onReady() { view.post { onReady() } }
            },
            "Android",
        )
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true

            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse {
                val name = request.url.toString().removePrefix(ORIGIN)
                val type = assetTypes[name]
                    ?: return WebResourceResponse("text/plain", "utf-8", 404, "Not found", emptyMap(), ByteArrayInputStream(ByteArray(0)))
                return WebResourceResponse(type, if (name == "body.bin") null else "utf-8", context.assets.open("body/$name"))
            }
        }
        loadUrl("${ORIGIN}index.html")
    }
