package com.sys32.jim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class JimPalette(val id:String,val name:String,val mood:String,val background:Color,val surface:Color,val surfaceAlt:Color,val accent:Color,val text:Color,val muted:Color,val darkContent:Boolean=true)
private val JimPalettes = listOf(
    JimPalette("lime","Electric Lime","Focused • energetic",Color(0xFF090B0A),Color(0xFF141816),Color(0xFF1C221F),Color(0xFFC6F36B),Color(0xFFF0F3ED),Color(0xFF89928C)),
    JimPalette("ocean","Deep Ocean","Calm • disciplined",Color(0xFF07111C),Color(0xFF101F30),Color(0xFF192D42),Color(0xFF63D6E8),Color(0xFFEAF5FA),Color(0xFF8CA7B7)),
    JimPalette("violet","Pulse Violet","Creative • bold",Color(0xFF100D1B),Color(0xFF1C1730),Color(0xFF29213F),Color(0xFFB9A0FF),Color(0xFFF2EDFF),Color(0xFFA69BBF)),
    JimPalette("ember","Warm Ember","Driven • intense",Color(0xFF17100E),Color(0xFF251916),Color(0xFF35221D),Color(0xFFFFA477),Color(0xFFFFF1E9),Color(0xFFBBA096)),
    JimPalette("forest","Evergreen","Grounded • balanced",Color(0xFF09130F),Color(0xFF14231B),Color(0xFF1D3025),Color(0xFF9BDD9A),Color(0xFFECF5EB),Color(0xFF91A997)),
    JimPalette("rose","Rose Quartz","Warm • uplifting",Color(0xFF190F16),Color(0xFF281923),Color(0xFF392331),Color(0xFFFFA8C8),Color(0xFFFFF0F5),Color(0xFFB99AA8)),
    JimPalette("mist","Arctic Mist","Clear • refreshing",Color(0xFFF0F4F7),Color(0xFFFFFFFF),Color(0xFFE3EBF0),Color(0xFF167E91),Color(0xFF15232B),Color(0xFF647984),false),
    JimPalette("sand","Soft Sand","Quiet • warm",Color(0xFFF5F0E7),Color(0xFFFFFCF5),Color(0xFFECE3D5),Color(0xFF967044),Color(0xFF2B241C),Color(0xFF817566),false)
)
private val LocalJimPalette = androidx.compose.runtime.staticCompositionLocalOf { JimPalettes.first() }
private val Ink: Color @Composable get() = LocalJimPalette.current.background
private val Panel: Color @Composable get() = LocalJimPalette.current.surface
private val Panel2: Color @Composable get() = LocalJimPalette.current.surfaceAlt
private val Lime: Color @Composable get() = LocalJimPalette.current.accent
private val Muted: Color @Composable get() = LocalJimPalette.current.muted
private val Paper: Color @Composable get() = LocalJimPalette.current.text

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9,11,10)
        window.navigationBarColor = android.graphics.Color.rgb(9,11,10)
        setContent { JimApp(TrainingStore(applicationContext)) }
    }
}

@Composable
private fun JimApp(store: TrainingStore) {
    var tab by remember { mutableStateOf("Today") }
    var paletteId by remember { mutableStateOf(store.theme) }
    val palette = JimPalettes.firstOrNull { it.id == paletteId } ?: JimPalettes.first()
    var mode by remember { mutableStateOf(store.mode) }
    var goal by remember { mutableStateOf(store.goal) }
    var level by remember { mutableStateOf(store.level) }
    var days by remember { mutableIntStateOf(store.days) }
    var duration by remember { mutableIntStateOf(store.duration) }
    var plan by remember { mutableStateOf(store.loadPlan()) }
    var logs by remember { mutableStateOf(store.loadLogs()) }
    var targets by remember { mutableStateOf(setOf("Chest","Back","Shoulders","Arms","Legs","Core")) }
    var search by remember { mutableStateOf("") }
    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }
    var active by remember { mutableStateOf(false) }
    var sessionTitle by remember { mutableStateOf("Training session") }
    var sessionStarted by remember { mutableLongStateOf(0L) }
    var currentExercise by remember { mutableIntStateOf(0) }
    var sets by remember { mutableStateOf(listOf<LoggedSet>()) }
    var repsInput by remember { mutableStateOf("10") }
    var weightInput by remember { mutableStateOf("0") }
    var rest by remember { mutableIntStateOf(0) }
    var restEnabled by remember { mutableStateOf(false) }

    LaunchedEffect(restEnabled, rest) {
        while (restEnabled && rest > 0) { delay(1000); rest -= 1 }
        if (rest == 0) restEnabled = false
    }

    fun startWorkout(items: List<Exercise>, title: String) {
        if (items.isEmpty()) return
        plan = items; store.savePlan(items.map { it.id })
        sessionTitle = title; sessionStarted = System.currentTimeMillis()
        sets = emptyList(); currentExercise = 0; active = true; tab = "Today"
    }
    fun finishWorkout() {
        val elapsed = ((System.currentTimeMillis() - sessionStarted) / 60000).toInt().coerceAtLeast(1)
        if (sets.isNotEmpty()) {
            val log = WorkoutLog(System.currentTimeMillis(), sessionTitle, elapsed, sets)
            logs = listOf(log) + logs; store.saveLogs(logs)
        }
        active = false; restEnabled = false; rest = 0; tab = "Progress"
    }

    CompositionLocalProvider(LocalJimPalette provides palette) {
    MaterialTheme(colorScheme = if (palette.darkContent) darkColorScheme(background=Ink,surface=Panel,primary=Lime,onPrimary=Ink,onBackground=Paper,onSurface=Paper,secondary=Lime) else lightColorScheme(background=Ink,surface=Panel,primary=Lime,onPrimary=Color.White,onBackground=Paper,onSurface=Paper,secondary=Lime)) {
        Scaffold(containerColor=Ink, bottomBar={
            NavigationBar(containerColor=Panel) {
                listOf(Triple("Today",Icons.Rounded.GridView,"Today"),Triple("Plan",Icons.Rounded.CalendarMonth,"Plan"),Triple("Explore",Icons.Rounded.Explore,"Explore"),Triple("Progress",Icons.Rounded.Insights,"Progress")).forEach { (label,icon,route) ->
                    NavigationBarItem(selected=tab==route,onClick={ if (!active) tab=route },icon={Icon(icon,null)},label={Text(label,fontSize=10.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=Lime,selectedTextColor=Lime,indicatorColor=Panel2,unselectedIconColor=Muted,unselectedTextColor=Muted))
                }
            }
        }) { padding ->
            AnimatedContent(if(active) "Workout" else tab, label="pages") { page ->
                when(page) {
                    "Today" -> Dashboard(mode, plan, logs, onStart={ if(plan.isEmpty()) { val generated=TrainingData.plan(mode,goal,level,emptySet(),5); startWorkout(generated,"Quick session") } else startWorkout(plan,"Today's plan") }, onMode={ mode=it; store.mode=it }, onThemes={tab="Themes"}, modifier=Modifier.padding(padding))
                    "Plan" -> PlanScreen(mode,goal,level,days,duration,targets,plan,
                        {mode=it;store.mode=it},{goal=it;store.goal=it},{level=it;store.level=it},{days=it;store.days=it},{duration=it;store.duration=it},
                        {m->targets=if(m in targets) targets-m else targets+m},
                        { val generated=TrainingData.plan(mode,goal,level,targets,if(duration<=30)4 else if(duration<=50)6 else 8); plan=generated;store.savePlan(generated.map{it.id}) },
                        {startWorkout(plan,"Custom training plan")}, Modifier.padding(padding))
                    "Explore" -> ExploreScreen(search,{search=it}, {selectedExercise=it}, Modifier.padding(padding))
                    "Progress" -> ProgressScreen(logs,Modifier.padding(padding))
                    "Themes" -> ThemePickerScreen(paletteId, { paletteId=it; store.theme=it }, Modifier.padding(padding))
                    else -> WorkoutScreen(plan,currentExercise,{currentExercise=it},sets,repsInput,{repsInput=it},weightInput,{weightInput=it},
                        { val ex=plan.getOrNull(currentExercise) ?: return@WorkoutScreen
                          val next=sets+LoggedSet(ex.id,ex.name,(sets.count{it.exerciseId==ex.id}+1),repsInput.toIntOrNull()?.coerceAtLeast(0)?:0,weightInput.toDoubleOrNull()?.coerceAtLeast(0.0)?:0.0)
                          sets=next; rest=90;restEnabled=true },
                        rest, {rest=it;restEnabled=it>0}, {restEnabled=false}, {finishWorkout()}, Modifier.padding(padding))
                }
            }
        }
        selectedExercise?.let { ex ->
            AlertDialog(onDismissRequest={selectedExercise=null},containerColor=Panel,title={Text(ex.name,color=Paper,fontWeight=FontWeight.Bold)},text={
                Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text("${ex.muscle.uppercase()}  •  ${ex.detail}",color=Lime,fontSize=11.sp,fontWeight=FontWeight.Bold)
                    MotionPreview(ex, Modifier.fillMaxWidth())
                    Text("EQUIPMENT  /  ${ex.equipment}",color=Muted,fontSize=11.sp)
                    Text("HOW TO",color=Lime,fontWeight=FontWeight.Bold,fontSize=10.sp);Text(ex.instructions,color=Paper)
                    Text("FORM CUES",color=Lime,fontWeight=FontWeight.Bold,fontSize=10.sp);Text(ex.cues,color=Paper)
                    Text("AVOID",color=Lime,fontWeight=FontWeight.Bold,fontSize=10.sp);Text(ex.mistakes,color=Paper)
                    Text("${ex.sets} sets  •  ${ex.reps} reps",color=Muted,fontSize=12.sp)
                }
            },confirmButton={TextButton(onClick={selectedExercise=null}){Text("CLOSE",color=Lime)}})
        }
    }
    }
}


@Composable
private fun Dashboard(mode:String,plan:List<Exercise>,logs:List<WorkoutLog>,onStart:()->Unit,onMode:(String)->Unit,onThemes:()->Unit,modifier:Modifier=Modifier){
 val dateLabel=SimpleDateFormat("EEEE • dd MMM",Locale.getDefault()).format(Date())
 val weekly=logs.filter{System.currentTimeMillis()-it.date<7L*24*60*60*1000}
 val totalSets=weekly.sumOf{it.sets.size}
 val groups=listOf("CHEST","BACK","SHOULDERS","ARMS","LEGS","CORE")
 val groupMuscles=mapOf("CHEST" to setOf("Chest"),"BACK" to setOf("Back"),"SHOULDERS" to setOf("Shoulders"),"ARMS" to setOf("Biceps","Triceps","Forearms"),"LEGS" to setOf("Quads","Hamstrings","Glutes","Calves"),"CORE" to setOf("Core"))
 val counts=groups.associateWith{g->weekly.flatMap{it.sets}.count{set->TrainingData.catalog.firstOrNull{it.id==set.exerciseId}?.muscle in groupMuscles[g].orEmpty()}}
 LazyColumn(modifier.fillMaxSize().background(Ink),contentPadding=PaddingValues(start=22.dp,end=22.dp,top=18.dp,bottom=28.dp),verticalArrangement=Arrangement.spacedBy(22.dp)){
 item{Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("JIM / TRAINING SYSTEM",color=Lime,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp);Text("Build with intent.",color=Paper,fontSize=29.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=(-1).sp)};Box(Modifier.size(42.dp).clip(CircleShape).background(Panel2).clickable(onClick=onThemes),Alignment.Center){Icon(Icons.Rounded.Person,null,tint=Lime)}}}
 item{Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Panel).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text("YOUR TRAINING MODE",color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp);Spacer(Modifier.weight(1f));Icon(Icons.Rounded.Tune,null,tint=Muted,modifier=Modifier.size(18.dp))};Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("GYM","HOME","CALISTHENICS").forEach{option->val selected=mode==option;Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if(selected)Lime else Panel2).clickable{onMode(option)}.padding(vertical=12.dp),contentAlignment=Alignment.Center){Text(option,color=if(selected)Ink else Muted,fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=.5.sp)}}};Text("Training that adapts to your space, equipment and goals.",color=Muted,fontSize=12.sp)}}
 item{Row(verticalAlignment=Alignment.Bottom){Column(Modifier.weight(1f)){Text(dateLabel.uppercase(),color=Muted,fontSize=10.sp,letterSpacing=1.5.sp);Text("Today focus",color=Paper,fontSize=24.sp,fontWeight=FontWeight.Bold)};Text(if(plan.isEmpty())"00 / 00" else "01 / ${plan.size}",color=Lime,fontSize=12.sp,fontWeight=FontWeight.Bold)}}
 item{Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Lime).padding(20.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(if(plan.isEmpty())"YOUR NEXT STEP" else plan.first().muscle.uppercase(),color=Ink.copy(alpha=.65f),fontSize=10.sp,fontWeight=FontWeight.Black,letterSpacing=1.5.sp);Text(if(plan.isEmpty())"Start with a plan." else "Strength\n& control",color=Ink,fontSize=28.sp,lineHeight=30.sp,fontWeight=FontWeight.Black,letterSpacing=(-1).sp);Text(if(plan.isEmpty())"Choose your focus and build a routine" else "${plan.size} exercises • ~${(plan.size*8).coerceAtLeast(20)} min",color=Ink.copy(alpha=.7f),fontSize=11.sp);Row(Modifier.clip(CircleShape).background(Ink).clickable(onClick=onStart).padding(horizontal=16.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){Text("START SESSION",color=Lime,fontSize=10.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp);Spacer(Modifier.width(8.dp));Icon(Icons.Rounded.ArrowForward,null,tint=Lime,modifier=Modifier.size(14.dp))}};Box(Modifier.size(104.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFFACD653)),Alignment.Center){Icon(Icons.Rounded.FitnessCenter,null,tint=Ink,modifier=Modifier.size(58.dp))}}}
 item{Row(verticalAlignment=Alignment.CenterVertically){Text("MUSCLE MAP",color=Paper,fontSize=17.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Text("LAST 7 DAYS",color=Lime,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)}}
 item{Column(verticalArrangement=Arrangement.spacedBy(9.dp)){groups.chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){row.forEach{name->val count=counts[name]?:0;Column(Modifier.weight(1f).clip(RoundedCornerShape(17.dp)).background(Panel).padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text(name,color=Paper,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=.8.sp);Spacer(Modifier.weight(1f));Text("$count sets",color=Lime,fontSize=10.sp,fontWeight=FontWeight.Bold)};LinearProgressIndicator(progress={(count/12f).coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),color=Lime,trackColor=Panel2)}}}}}}
 item{Row(verticalAlignment=Alignment.CenterVertically){Text("WEEKLY LOAD",color=Paper,fontSize=17.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Text("$totalSets SETS LOGGED",color=Lime,fontSize=9.sp,fontWeight=FontWeight.Bold)}}
 item{WeeklyLoad(logs)}
 item{Text("RECENT ACTIVITY",color=Paper,fontSize=17.sp,fontWeight=FontWeight.Bold)}
 if(logs.isEmpty())item{EmptyCard("Your training history will appear here after your first workout.")}else items(logs.take(2)){LogCard(it)}
 item{Text("JIM / CONSISTENCY OVER INTENSITY",color=Muted,fontSize=9.sp,letterSpacing=1.5.sp)}
 }
}

@Composable
private fun WeeklyLoad(logs:List<WorkoutLog>){
 val dow=java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)
 val labels=listOf("S","M","T","W","T","F","S")
 val values=(6 downTo 0).map{offset->val start=java.util.Calendar.getInstance().apply{add(java.util.Calendar.DAY_OF_YEAR,-offset);set(java.util.Calendar.HOUR_OF_DAY,0);set(java.util.Calendar.MINUTE,0);set(java.util.Calendar.SECOND,0);set(java.util.Calendar.MILLISECOND,0)}.timeInMillis;logs.filter{it.date>=start&&it.date<start+86400000L}.sumOf{it.sets.size}.toFloat()}
 val max=values.maxOrNull()?.coerceAtLeast(1f)?:1f
 Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Panel).padding(18.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.Bottom){values.forEachIndexed{index,value->Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)){Box(Modifier.width(24.dp).height(78.dp).clip(CircleShape).background(Panel2),Alignment.BottomCenter){Box(Modifier.fillMaxWidth().fillMaxHeight(if(value==0f) 0.04f else (value/max).coerceIn(.08f,1f)).clip(CircleShape).background(if(index==6)Lime else Color(0xFF65734E)))};Text(labels[(dow-7+index+70)%7],color=Muted,fontSize=10.sp)}}}
}
@Composable
private fun PlanScreen(mode:String,goal:String,level:String,days:Int,duration:Int,targets:Set<String>,plan:List<Exercise>,
 onMode:(String)->Unit,onGoal:(String)->Unit,onLevel:(String)->Unit,onDays:(Int)->Unit,onDuration:(Int)->Unit,onTarget:(String)->Unit,onGenerate:()->Unit,onStart:()->Unit,modifier:Modifier=Modifier) {
    LazyColumn(modifier.fillMaxSize().background(Ink),contentPadding=PaddingValues(22.dp),verticalArrangement=Arrangement.spacedBy(17.dp)) {
        item { Header("PROGRAM DESIGN","Build your routine.") }
        item { Section("TRAINING LOCATION") { Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf("GYM","HOME","CALISTHENICS").forEach{ChoiceChip(it,mode==it){onMode(it)}}} } }
        item { Section("PRIMARY GOAL") { Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf("Hypertrophy","Strength","Endurance").forEach{ChoiceChip(it,goal==it){onGoal(it)}}} } }
        item { Section("EXPERIENCE") { Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf("Beginner","Intermediate","Advanced").forEach{ChoiceChip(it,level==it){onLevel(it)}}} } }
        item { Section("TRAINING DAYS / WEEK") { Row(verticalAlignment=Alignment.CenterVertically){Text("$days days",color=Lime,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Text("2",color=Muted);Slider(value=days.toFloat(),onValueChange={onDays(it.toInt())},valueRange=2f..6f,steps=3,modifier=Modifier.weight(3f));Text("6",color=Muted)} } }
        item { Section("SESSION LENGTH") { Row(verticalAlignment=Alignment.CenterVertically){Text("$duration min",color=Lime,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Slider(value=duration.toFloat(),onValueChange={onDuration(it.toInt())},valueRange=20f..90f,steps=6,modifier=Modifier.weight(3f))} } }
        item { Section("TARGET MUSCLES  /  SELECT ANY") {
            TrainingData.muscles.chunked(3).forEach { row -> Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{muscle->FilterChip(selected=muscle in targets,onClick={onTarget(muscle)},label={Text(muscle,fontSize=10.sp)},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Lime,selectedLabelColor=Ink))}} }
        } }
        item { Button(onClick=onGenerate,modifier=Modifier.fillMaxWidth().height(54.dp),colors=ButtonDefaults.buttonColors(containerColor=Lime,contentColor=Ink),shape=RoundedCornerShape(16.dp)){Text("GENERATE MY ROUTINE",fontWeight=FontWeight.Black);Spacer(Modifier.width(8.dp));Icon(Icons.Rounded.AutoAwesome,null)} }
        if(plan.isNotEmpty()) {
            item { Row(verticalAlignment=Alignment.CenterVertically){Text("YOUR GENERATED PLAN",color=Paper,fontWeight=FontWeight.Bold,fontSize=17.sp);Spacer(Modifier.weight(1f));Text("${plan.size} MOVEMENTS",color=Lime,fontSize=9.sp,fontWeight=FontWeight.Bold)} }
            items(plan){ExerciseRow(it)}
            item { Button(onClick=onStart,modifier=Modifier.fillMaxWidth().height(52.dp),colors=ButtonDefaults.buttonColors(containerColor=Panel2,contentColor=Lime),shape=RoundedCornerShape(15.dp)){Text("START THIS PLAN",fontWeight=FontWeight.Bold);Icon(Icons.Rounded.PlayArrow,null)} }
        }
        item { Text("Plans are editable starting points. Adjust loads and stop if you feel pain.",color=Muted,fontSize=11.sp) }
    }
}

@Composable
private fun ExploreScreen(search:String,onSearch:(String)->Unit,onSelect:(Exercise)->Unit,modifier:Modifier=Modifier) {
    val filtered=TrainingData.catalog.filter{(it.name+" "+it.muscle+" "+it.equipment).contains(search,true)}
    LazyColumn(modifier.fillMaxSize().background(Ink),contentPadding=PaddingValues(22.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item { Header("MOVEMENT LIBRARY","Explore movement.") }
        item { OutlinedTextField(value=search,onValueChange=onSearch,modifier=Modifier.fillMaxWidth(),placeholder={Text("Search exercise, muscle or equipment")},leadingIcon={Icon(Icons.Rounded.Search,null)},trailingIcon={if(search.isNotEmpty()) IconButton(onClick={onSearch("")}){Icon(Icons.Rounded.Close,null)}},shape=RoundedCornerShape(15.dp),singleLine=true,colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Lime,unfocusedBorderColor=Panel2,focusedTextColor=Paper,unfocusedTextColor=Paper)) }
        item { Text("${filtered.size} MOVEMENTS",color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.3.sp) }
        item { MotionPreview(TrainingData.catalog.first { it.id=="squat" }, Modifier.fillMaxWidth()) }
        items(filtered){ExerciseRow(it){onSelect(it)}}
        if(filtered.isEmpty()) item { EmptyCard("No exercises match that search. Try a muscle group or equipment name.") }
    }
}

@Composable
private fun WorkoutScreen(plan:List<Exercise>,index:Int,onIndex:(Int)->Unit,sets:List<LoggedSet>,reps:String,onReps:(String)->Unit,weight:String,onWeight:(String)->Unit,onLog:()->Unit,rest:Int,onRest:(Int)->Unit,onStopRest:()->Unit,onFinish:()->Unit,modifier:Modifier=Modifier) {
    val ex=plan.getOrNull(index)
    LazyColumn(modifier.fillMaxSize().background(Ink),contentPadding=PaddingValues(22.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item { Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("LIVE SESSION",color=Lime,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp);Text("Stay focused.",color=Paper,fontSize=28.sp,fontWeight=FontWeight.ExtraBold)};TextButton(onClick=onFinish){Text("FINISH",color=Lime,fontWeight=FontWeight.Bold)} } }
        item { Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){plan.forEachIndexed{i,_->Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(if(i<=index) Lime else Panel2))} } }
        if(ex!=null) {
            item { Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp)).background(Panel).padding(19.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Text("EXERCISE ${index+1} / ${plan.size}",color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold)
                Text(ex.name,color=Paper,fontSize=25.sp,fontWeight=FontWeight.ExtraBold)
                Text("${ex.muscle.uppercase()} • ${ex.detail}",color=Lime,fontSize=10.sp,fontWeight=FontWeight.Bold)
                MotionPreview(ex, Modifier.fillMaxWidth())
                Text(ex.instructions,color=Paper,fontSize=13.sp)
                Text("CUE  /  ${ex.cues}",color=Muted,fontSize=11.sp)
                Text("${sets.count{it.exerciseId==ex.id}} of ${ex.sets} sets logged  •  Target ${ex.reps} reps",color=Lime,fontSize=11.sp,fontWeight=FontWeight.Bold)
            } }
            item { Section("LOG YOUR NEXT SET") {
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                    OutlinedTextField(value=reps,onValueChange=onReps,label={Text("Reps")},modifier=Modifier.weight(1f),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
                    OutlinedTextField(value=weight,onValueChange=onWeight,label={Text("Weight (kg)")},modifier=Modifier.weight(1f),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),singleLine=true)
                }
                Button(onClick=onLog,modifier=Modifier.fillMaxWidth().height(50.dp),colors=ButtonDefaults.buttonColors(containerColor=Lime,contentColor=Ink),shape=RoundedCornerShape(14.dp)){Icon(Icons.Rounded.Add,null);Text("LOG SET",fontWeight=FontWeight.Black)}
            } }
            if(rest>0) item { Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel2).padding(17.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)){
                Text("REST TIMER",color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp);Text(String.format(Locale.US,"%02d:%02d",rest/60,rest%60),color=Lime,fontSize=36.sp,fontWeight=FontWeight.ExtraBold)
                TextButton(onClick=onStopRest){Text("SKIP REST",color=Paper)}
            } }
            item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                OutlinedButton(onClick={onIndex((index-1).coerceAtLeast(0))},modifier=Modifier.weight(1f),enabled=index>0){Text("PREVIOUS")}
                Button(onClick={onIndex((index+1).coerceAtMost(plan.lastIndex))},modifier=Modifier.weight(1f),colors=ButtonDefaults.buttonColors(containerColor=Panel2,contentColor=Lime)){Text(if(index==plan.lastIndex)"LAST EXERCISE" else "NEXT EXERCISE")}
            } }
            item { Text("SETS COMPLETED",color=Paper,fontWeight=FontWeight.Bold,fontSize=15.sp) }
            items(sets.filter{it.exerciseId==ex.id}){s->Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Panel).padding(13.dp)){Text("SET ${s.set}",color=Muted);Spacer(Modifier.weight(1f));Text("${s.reps} reps  ×  ${s.weight} kg",color=Paper,fontWeight=FontWeight.Bold)}}
        }
        item { Text("Log only pain-free, controlled reps. You can finish at any time.",color=Muted,fontSize=11.sp) }
    }
}

@Composable
private fun ProgressScreen(logs:List<WorkoutLog>,modifier:Modifier=Modifier) {
    val all=logs.flatMap{it.sets}
    val volume=all.sumOf{it.reps*it.weight}
    val prs=all.groupBy{it.exerciseId}.values.count{group->group.maxOfOrNull{it.weight}?:0.0 > 0.0}
    LazyColumn(modifier.fillMaxSize().background(Ink),contentPadding=PaddingValues(22.dp),verticalArrangement=Arrangement.spacedBy(15.dp)) {
        item { Header("PERFORMANCE INTELLIGENCE","Progress, measured.") }
        item { Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){Metric("SESSIONS",logs.size.toString(),Modifier.weight(1f));Metric("TOTAL VOLUME","${volume.toInt()} kg",Modifier.weight(1f))} }
        item { Row(horizontalArrangement=Arrangement.spacedBy(9.dp)){Metric("SETS LOGGED",all.size.toString(),Modifier.weight(1f));Metric("MOVEMENTS",all.map{it.exerciseId}.distinct().size.toString(),Modifier.weight(1f))} }
        item { Text("TRAINING HISTORY",color=Paper,fontSize=17.sp,fontWeight=FontWeight.Bold) }
        if(logs.isEmpty()) item { EmptyCard("No workouts logged yet. Start a session and log your first set to see real progress here.") }
        items(logs){LogCard(it)}
        item { Text("Volume = logged reps × logged load. Bodyweight sets at 0 kg are tracked as sets/reps, not load volume. This is training history, not a medical recovery score.",color=Muted,fontSize=11.sp) }
    }
}

@Composable
private fun ThemePickerScreen(selected:String,onSelect:(String)->Unit,modifier:Modifier=Modifier) {
    LazyColumn(modifier.fillMaxSize().background(Ink),contentPadding=PaddingValues(22.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item { Header("PERSONALISE YOUR SPACE","Find your focus.") }
        item { Text("Choose a palette that makes you want to show up. Your choice is saved automatically.",color=Muted,fontSize=12.sp) }
        items(JimPalettes) { palette ->
            val active = palette.id == selected
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Panel).clickable { onSelect(palette.id) }.padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text(palette.name,color=Paper,fontWeight=FontWeight.Bold,fontSize=15.sp)
                    Text(palette.mood,color=Muted,fontSize=10.sp)
                    Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                        listOf(palette.background,palette.surface,palette.surfaceAlt,palette.accent,palette.text).forEach { swatch ->
                            Box(Modifier.size(width=34.dp,height=22.dp).clip(RoundedCornerShape(6.dp)).background(swatch))
                        }
                    }
                }
                if(active) Icon(Icons.Rounded.CheckCircle,null,tint=Lime,modifier=Modifier.size(24.dp))
                else Text("PREVIEW",color=Muted,fontSize=9.sp,fontWeight=FontWeight.Bold)
            }
        }
        item { Text("Light palettes use softer surfaces and darker text for readability. Workout data and routines stay unchanged when you switch themes.",color=Muted,fontSize=11.sp) }
    }
}

private data class MotionPose(val head:Offset,val shoulder:Offset,val hip:Offset,val elbow:Offset,val hand:Offset,val knee:Offset,val foot:Offset)
private fun pose(a:MotionPose,b:MotionPose,t:Float)=MotionPose(
 Offset(a.head.x+(b.head.x-a.head.x)*t,a.head.y+(b.head.y-a.head.y)*t),Offset(a.shoulder.x+(b.shoulder.x-a.shoulder.x)*t,a.shoulder.y+(b.shoulder.y-a.shoulder.y)*t),Offset(a.hip.x+(b.hip.x-a.hip.x)*t,a.hip.y+(b.hip.y-a.hip.y)*t),Offset(a.elbow.x+(b.elbow.x-a.elbow.x)*t,a.elbow.y+(b.elbow.y-a.elbow.y)*t),Offset(a.hand.x+(b.hand.x-a.hand.x)*t,a.hand.y+(b.hand.y-a.hand.y)*t),Offset(a.knee.x+(b.knee.x-a.knee.x)*t,a.knee.y+(b.knee.y-a.knee.y)*t),Offset(a.foot.x+(b.foot.x-a.foot.x)*t,a.foot.y+(b.foot.y-a.foot.y)*t))
@Composable
private fun MotionPreview(exercise:Exercise,modifier:Modifier=Modifier){
 val transition=rememberInfiniteTransition(label="exercise-cycle")
 val phase by transition.animateFloat(0f,1f,infiniteRepeatable(tween(2200),RepeatMode.Reverse),label="rep-phase")
 val accent=Lime
 val standing=MotionPose(Offset(.39f,.13f),Offset(.42f,.31f),Offset(.46f,.55f),Offset(.56f,.39f),Offset(.61f,.54f),Offset(.48f,.76f),Offset(.58f,.91f))
 val squat=MotionPose(Offset(.39f,.24f),Offset(.42f,.40f),Offset(.49f,.61f),Offset(.58f,.46f),Offset(.63f,.59f),Offset(.62f,.76f),Offset(.72f,.91f))
 val push=MotionPose(Offset(.18f,.43f),Offset(.29f,.49f),Offset(.58f,.55f),Offset(.34f,.63f),Offset(.29f,.82f),Offset(.76f,.65f),Offset(.91f,.70f))
 val pushLow=push.copy(head=Offset(.18f,.52f),shoulder=Offset(.29f,.58f),hip=Offset(.58f,.61f),elbow=Offset(.40f,.64f))
 val curlLow=standing.copy(elbow=Offset(.55f,.40f),hand=Offset(.61f,.57f))
 val curlHigh=standing.copy(elbow=Offset(.55f,.40f),hand=Offset(.54f,.27f))
 val rowLow=standing.copy(shoulder=Offset(.40f,.32f),hip=Offset(.55f,.57f),elbow=Offset(.62f,.48f),hand=Offset(.67f,.62f),knee=Offset(.53f,.77f))
 val rowHigh=rowLow.copy(elbow=Offset(.53f,.47f),hand=Offset(.49f,.57f))
 val hinge=standing.copy(shoulder=Offset(.48f,.37f),hip=Offset(.55f,.57f),elbow=Offset(.61f,.46f),hand=Offset(.66f,.66f),knee=Offset(.49f,.77f))
 val bridge=MotionPose(Offset(.18f,.65f),Offset(.30f,.69f),Offset(.58f,.77f),Offset(.34f,.78f),Offset(.29f,.85f),Offset(.70f,.77f),Offset(.88f,.91f))
 val bridgeHigh=bridge.copy(hip=Offset(.58f,.59f),shoulder=Offset(.30f,.68f))
 val pair:Pair<MotionPose,MotionPose> = when(exercise.id){
 "squat","legpress" -> standing to squat
 "pushup" -> push to pushLow
 "curl" -> curlLow to curlHigh
 "pullup","chinup" -> standing.copy(hand=Offset(.61f,.25f),elbow=Offset(.55f,.31f),knee=Offset(.49f,.75f)) to standing.copy(hand=Offset(.61f,.13f),elbow=Offset(.55f,.25f),knee=Offset(.49f,.75f))
 "row","latpulldown","facepull" -> rowLow to rowHigh
 "rdl" -> standing to hinge
 "bridge" -> bridge to bridgeHigh
 "ohp" -> standing.copy(hand=Offset(.61f,.52f)) to standing.copy(hand=Offset(.59f,.10f),elbow=Offset(.55f,.24f))
 "lateral" -> standing.copy(hand=Offset(.61f,.54f)) to standing.copy(hand=Offset(.76f,.30f),elbow=Offset(.62f,.35f))
 "triceps" -> standing.copy(hand=Offset(.57f,.12f),elbow=Offset(.54f,.25f)) to standing.copy(hand=Offset(.59f,.23f),elbow=Offset(.54f,.25f))
 "calf" -> standing to standing.copy(foot=Offset(.58f,.85f),knee=Offset(.48f,.72f))
 "plank" -> push to push.copy(hip=Offset(.58f,.58f))
 "deadbug" -> bridge.copy(head=Offset(.18f,.68f),shoulder=Offset(.29f,.69f),hip=Offset(.57f,.72f),elbow=Offset(.22f,.59f),hand=Offset(.13f,.53f),knee=Offset(.68f,.61f),foot=Offset(.79f,.52f)) to bridge.copy(head=Offset(.18f,.68f),shoulder=Offset(.29f,.69f),hip=Offset(.57f,.72f),elbow=Offset(.22f,.59f),hand=Offset(.13f,.53f),knee=Offset(.72f,.78f),foot=Offset(.91f,.83f))
 else -> standing to squat
 }
 val current=pose(pair.first,pair.second,phase)
 Column(modifier.clip(RoundedCornerShape(18.dp)).background(Panel2).padding(12.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){Text("MOVEMENT / "+exercise.name.uppercase(),color=Lime,fontSize=9.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp);Spacer(Modifier.weight(1f));Text("FORM CYCLE",color=Muted,fontSize=8.sp,fontWeight=FontWeight.Bold)}
  Canvas(Modifier.fillMaxWidth().height(154.dp)){
   fun p(o:Offset)=Offset(o.x*size.width,o.y*size.height)
   val bone=Color(0xFFD1D9D0);val floor=size.height*.93f
   drawLine(Color(0xFF65734E),Offset(size.width*.08f,floor),Offset(size.width*.94f,floor),2.dp.toPx())
   val h=p(current.head);val s=p(current.shoulder);val hip=p(current.hip);val e=p(current.elbow);val hand=p(current.hand);val knee=p(current.knee);val foot=p(current.foot)
   drawLine(bone,h,s,5.dp.toPx());drawLine(accent,s,hip,8.dp.toPx());drawLine(bone,s,e,6.dp.toPx());drawLine(bone,e,hand,6.dp.toPx());drawLine(bone,hip,knee,7.dp.toPx());drawLine(bone,knee,foot,7.dp.toPx())
   drawCircle(accent,11.dp.toPx(),h);listOf(s,hip,e,knee).forEach{drawCircle(accent,5.dp.toPx(),it)}
   if(exercise.id=="pullup"||exercise.id=="chinup") drawLine(bone,Offset(size.width*.25f,size.height*.07f),Offset(size.width*.72f,size.height*.07f),4.dp.toPx())
   if(exercise.id=="bench"||exercise.id=="incline_db") drawLine(Color(0xFF89928C),Offset(size.width*.12f,size.height*.72f),Offset(size.width*.82f,size.height*.72f),5.dp.toPx())
   if(exercise.id=="pushup"||exercise.id=="plank") drawCircle(accent,4.dp.toPx(),hand)
  }
  Text(exercise.cues,color=Paper,fontSize=10.sp)
 }
}
@Composable
private fun Header(kicker:String,title:String){Column(verticalArrangement=Arrangement.spacedBy(5.dp)){Text(kicker,color=Lime,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.7.sp);Text(title,color=Paper,fontSize=28.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=(-.7).sp)}}
@Composable
private fun Section(title:String,content:@Composable ColumnScope.()->Unit){Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Panel).padding(15.dp),verticalArrangement=Arrangement.spacedBy(11.dp)){Text(title,color=Muted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp);content()}}
@Composable
private fun ChoiceChip(label:String,selected:Boolean,onClick:()->Unit){Surface(onClick=onClick,shape=RoundedCornerShape(10.dp),color=if(selected)Lime else Panel2){Text(label,color=if(selected)Ink else Paper,fontSize=9.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=10.dp,vertical=10.dp))}}
@Composable
private fun ExerciseRow(ex:Exercise,onClick:()->Unit={}){Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).clickable(onClick=onClick).padding(14.dp),verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(43.dp).clip(RoundedCornerShape(12.dp)).background(Panel2),Alignment.Center){Icon(Icons.Rounded.FitnessCenter,null,tint=Lime)};Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){Text(ex.name,color=Paper,fontWeight=FontWeight.SemiBold,fontSize=13.sp);Text("${ex.muscle.uppercase()} • ${ex.detail}",color=Muted,fontSize=9.sp)};Icon(Icons.Rounded.ChevronRight,null,tint=Muted)}}
@Composable
private fun Metric(label:String,value:String,modifier:Modifier=Modifier){Column(modifier.clip(RoundedCornerShape(17.dp)).background(Panel).padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){Text(label,color=Muted,fontSize=9.sp,fontWeight=FontWeight.Bold);Text(value,color=Paper,fontSize=24.sp,fontWeight=FontWeight.ExtraBold)}}
@Composable
private fun LogCard(log:WorkoutLog){Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text(log.title,color=Paper,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Text(SimpleDateFormat("dd MMM",Locale.getDefault()).format(Date(log.date)),color=Lime,fontSize=10.sp)};Text("${log.sets.size} sets • ${log.duration} min • ${log.volume.toInt()} kg-reps",color=Muted,fontSize=11.sp)}}
@Composable
private fun EmptyCard(message:String){Text(message,color=Muted,fontSize=12.sp,modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).padding(17.dp))}
