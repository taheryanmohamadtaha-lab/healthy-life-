package ir.healthylife.companion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

// ================= Shared components =================

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) { Column(Modifier.padding(16.dp), content = content) }
}

@Composable
fun SectionTitle(t: String) {
    Text(
        t, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
    )
}

@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun GradientHeader(title: String, subtitle: String) {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(cs.primaryContainer, cs.secondaryContainer)))
            .padding(20.dp),
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = cs.onPrimaryContainer)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = cs.onPrimaryContainer)
        }
    }
}

@Composable
fun AdviceBanner(a: Advice) {
    if (a.level == Level.OK) return
    val cs = MaterialTheme.colorScheme
    val strong = a.level == Level.STOP || a.level == Level.EMERGENCY
    SoftCard(container = if (strong) cs.errorContainer else cs.secondaryContainer) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, null)
            Spacer(Modifier.width(8.dp))
            Text(a.title, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Text(a.message, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun StatTile(modifier: Modifier, title: String, value: String, sub: String = "", container: Color) {
    Card(
        modifier, shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun LineChart(points: List<Pair<String, Float>>, target: Float, modifier: Modifier = Modifier) {
    val line = MaterialTheme.colorScheme.primary
    val tgt = MaterialTheme.colorScheme.secondary
    val grid = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier.fillMaxWidth().height(180.dp)) {
        if (points.isEmpty()) return@Canvas
        val vals = points.map { it.second } + target
        val mn = vals.min() - 1f
        val mx = vals.max() + 1f
        val w = size.width
        val h = size.height
        // RTL: oldest point on the right
        fun x(i: Int): Float = if (points.size == 1) w / 2 else w - w * i / (points.size - 1)
        fun y(v: Float): Float = h - (v - mn) / (mx - mn) * h
        for (k in 0..3) {
            val yy = h * k / 3
            drawLine(grid, Offset(0f, yy), Offset(w, yy), 1f)
        }
        drawLine(tgt, Offset(0f, y(target)), Offset(w, y(target)), 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
        val path = Path()
        points.forEachIndexed { i, p -> if (i == 0) path.moveTo(x(i), y(p.second)) else path.lineTo(x(i), y(p.second)) }
        drawPath(path, line, style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        points.forEachIndexed { i, p -> drawCircle(line, 8f, Offset(x(i), y(p.second))) }
    }
}

// ================= Root & navigation =================

private data class Tab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun AppRoot(vm: MainVM = viewModel()) {
    val p by vm.profile.collectAsState()
    val dark = when (p.themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    HlcTheme(dark) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { RootScaffold(vm) }
    }
}

@Composable
private fun RootScaffold(vm: MainVM) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tabs = listOf(
        Tab("home", "خانه", Icons.Filled.Home),
        Tab("move", "تحرک روزانه", Icons.Filled.DirectionsWalk),
        Tab("food", "تغذیه", Icons.Filled.Restaurant),
        Tab("progress", "پیشرفت من", Icons.Filled.ShowChart),
        Tab("profile", "پروفایل", Icons.Filled.Person),
    )
    Scaffold(
        bottomBar = {
            if (route in tabs.map { it.route }) {
                NavigationBar {
                    tabs.forEach { t ->
                        NavigationBarItem(
                            selected = route == t.route,
                            onClick = {
                                nav.navigate(t.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(t.icon, null) },
                            label = { Text(t.label, fontSize = 10.sp, maxLines = 1) },
                        )
                    }
                }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") { HomeScreen(vm, nav) }
            composable("move") { MoveScreen(vm, nav) }
            composable("food") { FoodScreen(vm) }
            composable("progress") { ProgressScreen(vm) }
            composable("profile") { ProfileScreen(vm) }
            composable("assistant") { AssistantScreen(vm, nav) }
            composable("exercise/{id}") { e -> ExerciseScreen(e.arguments?.getString("id") ?: "", vm, nav) }
        }
    }
}

// ================= Home =================

@Composable
fun HomeScreen(vm: MainVM, nav: NavHostController) {
    val p by vm.profile.collectAsState()
    val log by vm.log.collectAsState()
    val done by vm.done.collectAsState()
    val weights by vm.weights.collectAsState()
    val ctx = LocalContext.current
    val today = LocalDate.now()
    val advice = remember(log) { SafetyEngine.assess(log) }
    val plan = remember(advice) { Exercises.planFor(advice) }
    val doneToday = done.filter { it.date == today.toString() }.map { it.exerciseId }.toSet()
    var showCheckin by remember { mutableStateOf(false) }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    val current = weights.lastOrNull()?.kg ?: p.weightKg
    val start = weights.firstOrNull()?.kg ?: p.weightKg
    val goalProgress = if (start > p.targetKg) ((start - current) / (start - p.targetKg)).coerceIn(0f, 1f) else 1f
    val mealPlan = remember(today) { Nutrition.planFor(today) }
    val next = Schedule.next(p, LocalTime.now().let { it.hour * 60 + it.minute })
    val cs = MaterialTheme.colorScheme

    ScreenColumn {
        GradientHeader(
            "سلام ${p.name.ifBlank { "دوست عزیز" }} 🌿",
            Jalali.format(today) + "\n" + Progress.quote(today),
        )
        AdviceBanner(advice)

        SoftCard {
            Text("ثبت وضعیت امروز", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            if (log?.checkedIn == true) {
                Text("درد کمر ${log!!.backPain.fa()} از ۱۰ ، درد پا ${log!!.legPain.fa()} از ۱۰")
            } else {
                Text("پیش از شروع تحرک، میزان درد و حال خود را ثبت کنید تا برنامه امروز مطابق وضعیت شما تنظیم شود.")
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { showCheckin = true }) { Text(if (log?.checkedIn == true) "ویرایش" else "ثبت وضعیت") }
        }

        SectionTitle("برنامهٔ تحرک امروز")
        SoftCard {
            if (plan.isEmpty()) {
                Text("امروز تمرینی توصیه نمی‌شود. لطفاً به توصیهٔ بالا توجه کنید.")
            } else {
                Text("${doneToday.size.fa()} از ${plan.size.fa()} انجام شد", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { doneToday.count { it in plan }.toFloat() / plan.size },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                )
                Spacer(Modifier.height(8.dp))
                plan.forEach { id ->
                    val ex = Exercises.byId(id) ?: return@forEach
                    Row(
                        Modifier.fillMaxWidth().clickable { nav.navigate("exercise/$id") }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(ex.emoji, fontSize = 22.sp)
                        Spacer(Modifier.width(10.dp))
                        Text(ex.title, Modifier.weight(1f))
                        if (id in doneToday) Icon(Icons.Filled.Check, null, tint = cs.primary)
                    }
                }
            }
        }

        SectionTitle("وعده‌های امروز")
        SoftCard {
            mealPlan.forEach { (meal, dishes) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(meal, fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp))
                    Text(dishes.joinToString("، ") { it.name }, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(Modifier.weight(1f), "وزن فعلی", "${current.fa1()} کیلو", "هدف ${p.targetKg.fa1()}", cs.primaryContainer)
            StatTile(Modifier.weight(1f), "پیشرفت هدف", "${(goalProgress * 100).toInt().fa()}٪", "", cs.secondaryContainer)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                Modifier.weight(1f), shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = cs.tertiaryContainer),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WaterDrop, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("آب", style = MaterialTheme.typography.labelMedium)
                    }
                    Text("${(log?.water ?: 0).fa()} از ۸ لیوان", fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { vm.addWater(-1) }) { Icon(Icons.Filled.Remove, "کم") }
                        IconButton(onClick = { vm.addWater(1) }) { Icon(Icons.Filled.Add, "زیاد") }
                    }
                }
            }
            StatTile(Modifier.weight(1f), "یادآور بعدی", next.title, Schedule.clock(next.minute), cs.surfaceVariant)
        }

        OutlinedButton(onClick = { nav.navigate("assistant") }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Chat, null)
            Spacer(Modifier.width(8.dp))
            Text("دستیار تندرستی")
        }
        Text(
            "این برنامه جایگزین پزشک یا فیزیوتراپیست نیست.",
            style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
        )
    }

    if (showCheckin) {
        CheckInDialog(
            initial = vm.currentLog(),
            onDismiss = { showCheckin = false },
            onSave = { vm.saveLog(it); showCheckin = false },
        )
    }
}

@Composable
private fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, steps: Int, onChange: (Float) -> Unit) {
    Text("$label: ${value.toInt().fa()}", style = MaterialTheme.typography.bodyMedium)
    Slider(value = value, onValueChange = onChange, valueRange = range, steps = steps)
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onChange)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun CheckInDialog(initial: DailyLog, onDismiss: () -> Unit, onSave: (DailyLog) -> Unit) {
    var back by remember { mutableFloatStateOf(initial.backPain.toFloat()) }
    var leg by remember { mutableFloatStateOf(initial.legPain.toFloat()) }
    var mob by remember { mutableFloatStateOf(initial.mobility.toFloat()) }
    var energy by remember { mutableFloatStateOf(initial.energy.toFloat()) }
    var sleep by remember { mutableFloatStateOf(initial.sleep.toFloat()) }
    var numb by remember { mutableStateOf(initial.numbness) }
    var weak by remember { mutableStateOf(initial.weakness) }
    var worse by remember { mutableStateOf(initial.worseAfterActivity) }
    var red by remember { mutableStateOf(initial.redFlag) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("وضعیت امروز") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                LabeledSlider("درد کمر (۰ تا ۱۰)", back, 0f..10f, 9) { back = it }
                LabeledSlider("درد پا (۰ تا ۱۰)", leg, 0f..10f, 9) { leg = it }
                LabeledSlider("تحرک‌پذیری (۱ تا ۵)", mob, 1f..5f, 3) { mob = it }
                LabeledSlider("انرژی (۱ تا ۵)", energy, 1f..5f, 3) { energy = it }
                LabeledSlider("کیفیت خواب (۱ تا ۵)", sleep, 1f..5f, 3) { sleep = it }
                CheckRow("بی‌حسی یا مورمور جدید یا بدتر شده", numb) { numb = it }
                CheckRow("ضعف جدید یا بدتر شدهٔ پا", weak) { weak = it }
                CheckRow("بعد از فعالیت قبلی درد بیشتر شد", worse) { worse = it }
                CheckRow("تغییر جدید در کنترل ادرار/مدفوع، بی‌حسی بین پاها، یا ضعف سریع‌پیشرونده", red) { red = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    initial.copy(
                        backPain = back.toInt(), legPain = leg.toInt(), mobility = mob.toInt(), energy = energy.toInt(),
                        sleep = sleep.toInt(), numbness = numb, weakness = weak, worseAfterActivity = worse,
                        redFlag = red, checkedIn = true,
                    ),
                )
            }) { Text("ثبت") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("بستن") } },
    )
}

// ================= Movement =================

@Composable
fun MoveScreen(vm: MainVM, nav: NavHostController) {
    val p by vm.profile.collectAsState()
    val log by vm.log.collectAsState()
    val done by vm.done.collectAsState()
    val advice = remember(log) { SafetyEngine.assess(log) }
    val today = LocalDate.now()
    val cs = MaterialTheme.colorScheme
    val unlocked = Exercises.unlocked(p.physioApproved).filter { !it.needsClinician || p.physioApproved }
    val locked = Exercises.all.filter { it.needsClinician && !p.physioApproved }

    ScreenColumn {
        GradientHeader("تحرک روزانه", "حرکت‌های ملایم؛ با درد ورزش نکنید.")
        AdviceBanner(advice)

        SectionTitle("این هفته")
        SoftCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                (6 downTo 0).map { today.minusDays(it.toLong()) }.forEach { d ->
                    val count = done.count { it.date == d.toString() }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(34.dp).clip(CircleShape)
                                .background(if (count > 0) cs.primary else cs.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (count > 0) count.fa() else "",
                                color = cs.onPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                            )
                        }
                        Text(Jalali.weekday(d).take(2), fontSize = 10.sp)
                    }
                }
            }
        }

        SectionTitle("تمرین‌های مجاز")
        unlocked.forEach { ex ->
            SoftCard(Modifier.clickable { nav.navigate("exercise/${ex.id}") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(ex.emoji, fontSize = 28.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(ex.title, fontWeight = FontWeight.Bold)
                        val mins = if (ex.id == "walk") SafetyEngine.walkMinutes(p.walkMinutes, advice) else ex.minutes
                        Text("${mins.fa()} دقیقه", style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Filled.PlayArrow, null, tint = cs.primary)
                }
            }
        }

        if (locked.isNotEmpty()) {
            SectionTitle("نیازمند تأیید فیزیوتراپیست")
            SoftCard(container = cs.surfaceVariant) {
                Text(
                    "این حرکات تا زمانی که فیزیوتراپیست شما آن‌ها را تأیید نکند غیرفعال هستند. پس از تأیید، می‌توانید از صفحهٔ پروفایل آن‌ها را فعال کنید.",
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(8.dp))
                locked.forEach { ex ->
                    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(ex.title, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        SectionTitle("برنامهٔ روزانه")
        SoftCard {
            Schedule.items(p).forEach {
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(Schedule.clock(it.minute), Modifier.width(60.dp), fontWeight = FontWeight.Bold)
                    Text(it.title)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "هر ${p.breakEveryMin.fa()} دقیقه نشستن، یک وقفهٔ کوتاه یادآوری می‌شود.",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        SoftCard(container = cs.errorContainer) {
            Text("نشانه‌های هشدار", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "اگر بی‌اختیاری ادرار یا مدفوع، بی‌حسی ناحیهٔ بین پاها، یا ضعف سریع‌پیشرونده در پا پیدا کردید، فوراً به اورژانس مراجعه کنید. " +
                    "این برنامه جایگزین پزشک یا فیزیوتراپیست نیست.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
fun ExerciseScreen(id: String, vm: MainVM, nav: NavHostController) {
    val ex = Exercises.byId(id)
    val p by vm.profile.collectAsState()
    val log by vm.log.collectAsState()
    val done by vm.done.collectAsState()
    if (ex == null || (ex.needsClinician && !p.physioApproved)) {
        ScreenColumn {
            Text("این تمرین فعال نیست.")
            Button(onClick = { nav.popBackStack() }) { Text("بازگشت") }
        }
        return
    }
    val advice = remember(log) { SafetyEngine.assess(log) }
    val base = if (ex.id == "walk") SafetyEngine.walkMinutes(p.walkMinutes, advice) else ex.minutes
    var minutes by remember(base) { mutableIntStateOf(base.coerceAtLeast(1)) }
    var remaining by remember(minutes) { mutableIntStateOf(minutes * 60) }
    var running by remember { mutableStateOf(false) }
    var restLeft by remember { mutableIntStateOf(0) }
    val isDone = done.any { it.date == vm.today && it.exerciseId == id }

    LaunchedEffect(running) {
        while (running && remaining > 0) {
            delay(1000)
            remaining--
        }
        if (remaining <= 0) running = false
    }
    LaunchedEffect(restLeft > 0) {
        while (restLeft > 0) {
            delay(1000)
            restLeft--
        }
    }

    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت") }
            Text("${ex.emoji} ${ex.title}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        AdviceBanner(advice)

        SoftCard {
            Text("مراحل", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            ex.steps.forEachIndexed { i, s ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    Text("${(i + 1).fa()}.", Modifier.width(26.dp), fontWeight = FontWeight.Bold)
                    Text(s, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("⚠️ ${ex.caution}", style = MaterialTheme.typography.bodySmall)
        }

        SoftCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { 1f - remaining / (minutes * 60f) },
                        modifier = Modifier.size(150.dp), strokeWidth = 10.dp,
                    )
                    val mm = remaining / 60
                    val ss = remaining % 60
                    Text(
                        "${mm.toString().padStart(2, '0')}:${ss.toString().padStart(2, '0')}".fa(),
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (ex.id == "walk") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (!running) minutes = (minutes - 1).coerceAtLeast(1) }) { Icon(Icons.Filled.Remove, "کم") }
                        Text("${minutes.fa()} دقیقه")
                        IconButton(onClick = { if (!running) minutes = (minutes + 1).coerceAtMost(60) }) { Icon(Icons.Filled.Add, "زیاد") }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { running = !running }, enabled = advice.level != Level.EMERGENCY) {
                        Icon(if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow, null)
                        Spacer(Modifier.width(4.dp))
                        Text(if (running) "توقف" else "شروع")
                    }
                    OutlinedButton(onClick = { running = false; restLeft = 30 }) { Text("استراحت ۳۰ ثانیه") }
                }
                if (restLeft > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text("استراحت: ${restLeft.fa()} ثانیه", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Button(
            onClick = { vm.setDone(id, minutes, !isDone) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (isDone) "علامت انجام‌شده را بردار" else "انجام شد ✓") }

        OutlinedButton(
            onClick = {
                running = false
                vm.saveLog(vm.currentLog().copy(worseAfterActivity = true, checkedIn = true))
                nav.popBackStack()
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("درد یا علائم بیشتر شد؛ توقف") }
    }
}
