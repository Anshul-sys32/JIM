package com.sys32.jim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090B0A)
private val Panel = Color(0xFF141816)
private val Panel2 = Color(0xFF1C221F)
private val Lime = Color(0xFFC6F36B)
private val Muted = Color(0xFF89928C)
private val Paper = Color(0xFFF0F3ED)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 11, 10)
        window.navigationBarColor = android.graphics.Color.rgb(9, 11, 10)
        setContent { JimApp() }
    }
}

@Composable
private fun JimApp() {
    var tab by remember { mutableStateOf("Today") }
    var mode by remember { mutableStateOf("GYM") }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Lime,
        onPrimary = Ink, onBackground = Paper, onSurface = Paper
    )) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF101411), contentColor = Paper) {
                    listOf(
                        Triple("Today", Icons.Rounded.GridView, "Today"),
                        Triple("Plan", Icons.Rounded.CalendarMonth, "Plan"),
                        Triple("Explore", Icons.Rounded.Explore, "Explore"),
                        Triple("Progress", Icons.Rounded.Insights, "Progress")
                    ).forEach { (label, icon, route) ->
                        NavigationBarItem(
                            selected = tab == route,
                            onClick = { tab = route },
                            icon = { Icon(icon, null) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Lime, selectedTextColor = Lime,
                                indicatorColor = Panel2, unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            AnimatedContent(tab, label = "main-tab") { page ->
                when (page) {
                    "Today" -> Dashboard(mode, { mode = it }, Modifier.padding(padding))
                    "Plan" -> PlanScreen(Modifier.padding(padding))
                    "Explore" -> ExploreScreen(Modifier.padding(padding))
                    else -> ProgressScreen(Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
private fun Dashboard(mode: String, onMode: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier.fillMaxSize().background(Ink),
        contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("JIM / TRAINING SYSTEM", color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Build with intent.", color = Paper, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
                }
                Box(Modifier.size(42.dp).clip(CircleShape).background(Panel2), Alignment.Center) {
                    Icon(Icons.Rounded.Person, null, tint = Lime)
                }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Panel)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("YOUR TRAINING MODE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Rounded.Tune, null, tint = Muted, modifier = Modifier.size(18.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("GYM", "HOME", "CALISTHENICS").forEach { option ->
                        val selected = mode == option
                        Box(
                            Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Lime else Panel2)
                                .clickable { onMode(option) }.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(option, color = if (selected) Ink else Muted, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = .5.sp)
                        }
                    }
                }
                Text("Training that adapts to your space, equipment and goals.", color = Muted, fontSize = 12.sp)
            }
        }
        item {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("MONDAY • 30 DEC", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                    Text("Today's focus", color = Paper, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Text("01 / 04", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Lime).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("UPPER BODY", color = Ink.copy(alpha = .65f), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Text("Strength\\n& control", color = Ink, fontSize = 28.sp, lineHeight = 30.sp, fontWeight = FontWeight.Black, letterSpacing = (-1).sp)
                    Text("6 exercises  •  ~50 min", color = Ink.copy(alpha = .7f), fontSize = 11.sp)
                    Row(Modifier.clip(CircleShape).background(Ink).clickable { }.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("START SESSION", color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Spacer(Modifier.width(8.dp)); Icon(Icons.Rounded.ArrowForward, null, tint = Lime, modifier = Modifier.size(14.dp))
                    }
                }
                Box(Modifier.size(104.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFFACD653)), Alignment.Center) {
                    Icon(Icons.Rounded.FitnessCenter, null, tint = Ink, modifier = Modifier.size(58.dp))
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("MUSCLE MAP", color = Paper, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f)); Text("SELECT TARGETS  ↗", color = Lime, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
        item { MuscleGrid() }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("WEEKLY LOAD", color = Paper, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f)); Text("VIEW ANALYTICS", color = Lime, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        item { WeeklyLoad() }
        item { Text("JIM / CONSISTENCY OVER INTENSITY", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp) }
    }
}

@Composable
private fun MuscleGrid() {
    val muscles = listOf("CHEST" to "72%", "BACK" to "48%", "SHOULDERS" to "64%", "ARMS" to "36%", "LEGS" to "82%", "CORE" to "55%")
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        muscles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                row.forEach { (name, value) ->
                    Column(Modifier.weight(1f).clip(RoundedCornerShape(17.dp)).background(Panel).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(name, color = Paper, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                            Spacer(Modifier.weight(1f)); Text(value, color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { value.removeSuffix("%").toFloat() / 100f },
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                            color = Lime, trackColor = Panel2
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyLoad() {
    val values = listOf(.38f, .62f, .48f, .9f, .56f, .18f, .08f)
    val days = listOf("M", "T", "W", "T", "F", "S", "S")
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Panel).padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
        values.forEachIndexed { index, value ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.width(24.dp).height(78.dp).clip(CircleShape).background(Panel2), Alignment.BottomCenter) {
                    Box(Modifier.fillMaxWidth().fillMaxHeight(value).clip(CircleShape).background(if (index == 3) Lime else Color(0xFF65734E)))
                }
                Text(days[index], color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun PlanScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(Ink).padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("PROGRAM DESIGN", color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Your training plan", color = Paper, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text("Build a split around your goals, schedule and recovery.", color = Muted, fontSize = 13.sp)
        listOf("Muscle-specific progression", "Full-body training", "Push / Pull / Legs", "Upper / Lower split").forEachIndexed { i, name ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).clickable { }.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Panel2), Alignment.Center) { Text("0${i+1}", color = Lime, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.width(14.dp)); Text(name, Modifier.weight(1f), color = Paper, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Rounded.ChevronRight, null, tint = Muted)
            }
        }
    }
}

@Composable
private fun ExploreScreen(modifier: Modifier = Modifier) {
    val exercises = listOf("Barbell bench press" to "CHEST • COMPOUND", "Pull-up" to "BACK • BODYWEIGHT", "Goblet squat" to "LEGS • COMPOUND", "Dumbbell lateral raise" to "SHOULDERS • ISOLATION", "Romanian deadlift" to "POSTERIOR CHAIN")
    Column(modifier.fillMaxSize().background(Ink).padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("MOVEMENT LIBRARY", color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Explore movement.", color = Paper, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        OutlinedTextField(value = "", onValueChange = {}, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search exercises") }, leadingIcon = { Icon(Icons.Rounded.Search, null) }, shape = RoundedCornerShape(16.dp), singleLine = true)
        exercises.forEach { (name, meta) ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).clickable { }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Panel2), Alignment.Center) { Icon(Icons.Rounded.FitnessCenter, null, tint = Lime) }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) { Text(name, color = Paper, fontWeight = FontWeight.SemiBold); Text(meta, color = Muted, fontSize = 9.sp, letterSpacing = .8.sp) }
                Icon(Icons.Rounded.PlayCircle, null, tint = Lime)
            }
        }
    }
}

@Composable
private fun ProgressScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(Ink).padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("PERFORMANCE INTELLIGENCE", color = Lime, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("Progress, measured.", color = Paper, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("SESSIONS", "12", "+3 this week", Modifier.weight(1f))
            MetricCard("VOLUME", "8.4t", "Last 30 days", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("STREAK", "4 days", "Keep it steady", Modifier.weight(1f))
            MetricCard("PERSONAL BESTS", "3", "This month", Modifier.weight(1f))
        }
        Text("MUSCLE RECOVERY", color = Paper, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        listOf("Chest" to .82f, "Back" to .55f, "Legs" to .34f, "Shoulders" to .9f).forEach { (name, ready) ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Panel).padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row { Text(name, color = Paper); Spacer(Modifier.weight(1f)); Text("${(ready*100).toInt()}% ready", color = Lime, fontSize = 11.sp) }
                LinearProgressIndicator(progress = { ready }, modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape), color = Lime, trackColor = Panel2)
            }
        }
        Text("Training insights will be calculated from your logged sessions. Sample metrics above are visual placeholders.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun MetricCard(title: String, value: String, hint: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(Panel).padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
        Text(value, color = Paper, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text(hint, color = Lime, fontSize = 10.sp)
    }
}
