package ir.healthylife.companion

import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import java.time.LocalDate

// ================= Nutrition =================

@Composable
fun FoodScreen(vm: MainVM) {
    val p by vm.profile.collectAsState()
    val weights by vm.weights.collectAsState()
    val foods by vm.foods.collectAsState()
    val log by vm.log.collectAsState()
    val today = LocalDate.now()
    val cs = MaterialTheme.colorScheme
    val current = weights.lastOrNull()?.kg ?: p.weightKg
    val targets = remember(p, weights) { Nutrition.targets(p, current, weights) }
    val eaten = Nutrition.totals(foods)
    val plan = remember(today) { Nutrition.planFor(today) }
    var showAdd by remember { mutableStateOf(false) }
    var showShop by remember { mutableStateOf(false) }

    ScreenColumn {
        GradientHeader("تغذیهٔ هوشمند", "غذاهای ایرانی، سبک و در دسترس؛ بدون رژیم سخت.")

        SoftCard {
            Text("هدف امروز: ${targets.kcal.fa()} کیلوکالری", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (eaten.kcal.toFloat() / targets.kcal).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            )
            Spacer(Modifier.height(6.dp))
            Text("مصرف‌شده: ${eaten.kcal.fa()} کیلوکالری", style = MaterialTheme.typography.bodySmall)
            Text(
                "پروتئین ${eaten.protein.fa()}/${targets.protein.fa()} گرم  •  کربوهیدرات ${eaten.carbs.fa()}/${targets.carbs.fa()} گرم  •  چربی ${eaten.fat.fa()}/${targets.fat.fa()} گرم",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(4.dp))
            Text("آب: ${(log?.water ?: 0).fa()} از ۸ لیوان", style = MaterialTheme.typography.bodySmall)
            Text(
                "مقادیر تقریبی‌اند. هیچ غذا یا رژیمی بیماری دیسک را درمان نمی‌کند.",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        SectionTitle("پیشنهاد امروز")
        plan.forEach { (meal, dishes) ->
            dishes.forEach { d ->
                SoftCard {
                    Text("$meal: ${d.name}", fontWeight = FontWeight.Bold)
                    Text("اندازه: ${d.portion}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "${d.kcal.fa()} کیلوکالری • پروتئین ${d.protein.fa()} • کربوهیدرات ${d.carbs.fa()} • چربی ${d.fat.fa()}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text("جایگزین: ${d.swap}", style = MaterialTheme.typography.bodySmall, color = cs.primary)
                    TextButton(onClick = { vm.addFood(meal, d.name, d.kcal, d.protein, d.carbs, d.fat) }) { Text("افزودن به دفتر غذا") }
                }
            }
        }
        if (p.foodNotes.isNotBlank()) {
            Text("ترجیحات/محدودیت‌های شما: ${p.foodNotes}", style = MaterialTheme.typography.bodySmall)
        }

        SectionTitle("دفتر غذای امروز")
        SoftCard {
            if (foods.isEmpty()) Text("هنوز چیزی ثبت نشده است.", style = MaterialTheme.typography.bodySmall)
            foods.forEach { f ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(f.name)
                        Text("${f.meal} • ${f.kcal.fa()} کیلوکالری", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { vm.deleteFood(f) }) { Icon(Icons.Filled.Delete, "حذف") }
                }
            }
            OutlinedButton(onClick = { showAdd = true }) {
                Icon(Icons.Filled.Add, null)
                Spacer(Modifier.width(6.dp))
                Text("افزودن دستی")
            }
        }

        OutlinedButton(onClick = { showShop = !showShop }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.ShoppingCart, null)
            Spacer(Modifier.width(8.dp))
            Text("فهرست خرید هفتگی")
        }
        if (showShop) ShoppingList(today)
    }

    if (showAdd) AddFoodDialog(onDismiss = { showAdd = false }) { m, n, k, pr, c, f ->
        vm.addFood(m, n, k, pr, c, f)
        showAdd = false
    }
}

@Composable
private fun ShoppingList(from: LocalDate) {
    val items = remember(from) { Nutrition.shoppingList(from) }
    val checked = remember { mutableStateListOf<String>() }
    SoftCard {
        Text("برای ۷ روز آینده", style = MaterialTheme.typography.bodySmall)
        items.forEach { (name, days) ->
            Row(
                Modifier.fillMaxWidth().clickable { if (name in checked) checked.remove(name) else checked.add(name) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(name in checked, { if (it) checked.add(name) else checked.remove(name) })
                Text(name, Modifier.weight(1f))
                Text("${days.fa()} روز", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun AddFoodDialog(onDismiss: () -> Unit, onAdd: (String, String, Int, Int, Int, Int) -> Unit) {
    var meal by remember { mutableStateOf(MEALS[0]) }
    var name by remember { mutableStateOf("") }
    var kcal by remember { mutableStateOf("") }
    var pr by remember { mutableStateOf("") }
    var carb by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    val num = KeyboardOptions(keyboardType = KeyboardType.Number)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("افزودن غذا") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MEALS.forEach { m -> FilterChip(selected = meal == m, onClick = { meal = m }, label = { Text(m) }) }
                }
                OutlinedTextField(name, { name = it }, label = { Text("نام غذا") }, singleLine = true)
                OutlinedTextField(kcal, { kcal = it }, label = { Text("کیلوکالری") }, singleLine = true, keyboardOptions = num)
                OutlinedTextField(pr, { pr = it }, label = { Text("پروتئین (گرم)") }, singleLine = true, keyboardOptions = num)
                OutlinedTextField(carb, { carb = it }, label = { Text("کربوهیدرات (گرم)") }, singleLine = true, keyboardOptions = num)
                OutlinedTextField(fat, { fat = it }, label = { Text("چربی (گرم)") }, singleLine = true, keyboardOptions = num)
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && kcal.toIntOrNull() != null,
                onClick = { onAdd(meal, name.trim(), kcal.toInt(), pr.toIntOrNull() ?: 0, carb.toIntOrNull() ?: 0, fat.toIntOrNull() ?: 0) },
            ) { Text("افزودن") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("بستن") } },
    )
}

// ================= Progress =================

@Composable
fun ProgressScreen(vm: MainVM) {
    val p by vm.profile.collectAsState()
    val weights by vm.weights.collectAsState()
    val logs by vm.recentLogs.collectAsState()
    val weekFoods by vm.weekFoods.collectAsState()
    val done by vm.done.collectAsState()
    val today = LocalDate.now()
    val cs = MaterialTheme.colorScheme
    var range by remember { mutableStateOf(30) }
    var showAdd by remember { mutableStateOf(false) }

    val current = weights.lastOrNull()?.kg ?: p.weightKg
    val start = weights.firstOrNull()?.kg ?: p.weightKg
    val bmi = Nutrition.bmi(current, p.heightCm)
    val change = current - start
    val pts = weights
        .filter { range == 0 || !LocalDate.parse(it.date).isBefore(today.minusDays(range.toLong())) }
        .map { Jalali.short(LocalDate.parse(it.date)) to it.kg }
    val rate = Nutrition.weeklyRate(weights)
    val targets = remember(p, weights) { Nutrition.targets(p, current, weights) }

    ScreenColumn {
        GradientHeader("پیشرفت من", Progress.quote(today))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(Modifier.weight(1f), "وزن فعلی", "${current.fa1()} کیلو", "هدف ${p.targetKg.fa1()}", cs.primaryContainer)
            StatTile(
                Modifier.weight(1f), "BMI", bmi.fa1(), Nutrition.bmiLabel(bmi),
                cs.secondaryContainer,
            )
        }
        SoftCard {
            val sign = if (change > 0) "+" else ""
            Text("تغییر از شروع: $sign${change.fa1()} کیلوگرم", fontWeight = FontWeight.Bold)
            if (rate != null) {
                Text("روند هفتگی اخیر: ${rate.fa1()} کیلوگرم در هفته", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                "هدف ایمن: حدود نیم کیلو در هفته یا کمتر. کاهش سریع وزن توصیه نمی‌شود. هدف کالری پیشنهادی: ${targets.kcal.fa()}.",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(range == 7, { range = 7 }, label = { Text("هفتگی") })
            FilterChip(range == 30, { range = 30 }, label = { Text("ماهانه") })
            FilterChip(range == 0, { range = 0 }, label = { Text("همه") })
        }
        SoftCard {
            if (pts.isEmpty()) Text("هنوز وزنی ثبت نشده است.")
            else {
                LineChart(pts, p.targetKg)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(pts.last().first, style = MaterialTheme.typography.bodySmall)
                    Text(pts.first().first, style = MaterialTheme.typography.bodySmall)
                }
                Text("خط‌چین: وزن هدف", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(6.dp))
            Button(onClick = { showAdd = true }) { Text("ثبت وزن امروز") }
        }

        SectionTitle("نقاط عطف")
        SoftCard {
            Progress.milestones(start, p.targetKg).forEach { m ->
                val reached = current <= m + 0.01f
                Row(Modifier.padding(vertical = 3.dp)) {
                    Text(if (reached) "✅" else "⬜")
                    Spacer(Modifier.width(8.dp))
                    Text("رسیدن به ${m.fa1()} کیلوگرم")
                }
            }
        }

        SectionTitle("گزارش هفتگی تغذیه")
        SoftCard {
            val byDay = weekFoods.groupBy { it.date }
            if (byDay.isEmpty()) Text("برای دیدن گزارش، چند روز غذای خود را ثبت کنید.", style = MaterialTheme.typography.bodySmall)
            else {
                val avgK = byDay.values.map { d -> d.sumOf { it.kcal } }.average().toInt()
                val avgP = byDay.values.map { d -> d.sumOf { it.protein } }.average().toInt()
                Text("روزهای ثبت‌شده: ${byDay.size.fa()} از ۷", style = MaterialTheme.typography.bodyMedium)
                Text("میانگین کالری: ${avgK.fa()} (هدف ${targets.kcal.fa()})", style = MaterialTheme.typography.bodyMedium)
                Text("میانگین پروتئین: ${avgP.fa()} گرم (هدف ${targets.protein.fa()})", style = MaterialTheme.typography.bodyMedium)
            }
        }

        SectionTitle("ژورنال سلامت")
        SoftCard {
            Text(Progress.painSummary(logs), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            val activeDays = done.filter { !LocalDate.parse(it.date).isBefore(today.minusDays(6)) }.map { it.date }.distinct().size
            Text("روزهای فعال در ۷ روز اخیر: ${activeDays.fa()}", style = MaterialTheme.typography.bodySmall)
        }
    }

    if (showAdd) {
        var txt by remember { mutableStateOf(current.toString()) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("وزن امروز (کیلوگرم)") },
            text = {
                OutlinedTextField(
                    txt, { txt = it }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    txt.replace('٫', '.').replace(',', '.').toFloatOrNull()?.takeIf { it in 30f..300f }?.let { vm.addWeight(it) }
                    showAdd = false
                }) { Text("ثبت") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("بستن") } },
        )
    }
}

// ================= Profile =================

@Composable
fun ProfileScreen(vm: MainVM) {
    val p by vm.profile.collectAsState()
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme

    var name by remember(p) { mutableStateOf(p.name) }
    var age by remember(p) { mutableStateOf(p.age.toString()) }
    var male by remember(p) { mutableStateOf(p.male) }
    var height by remember(p) { mutableStateOf(p.heightCm.toString()) }
    var weight by remember(p) { mutableStateOf(p.weightKg.toString()) }
    var target by remember(p) { mutableStateOf(p.targetKg.toString()) }
    var walk by remember(p) { mutableStateOf(p.walkMinutes.toString()) }
    var brk by remember(p) { mutableStateOf(p.breakEveryMin.toString()) }
    var notes by remember(p) { mutableStateOf(p.foodNotes) }
    var times by remember(p) { mutableStateOf(p.times) }
    var saved by remember { mutableStateOf(false) }
    val num = KeyboardOptions(keyboardType = KeyboardType.Number)
    val dec = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    val labels = listOf("روتین صبحگاهی", "تحرک ملایم", "صبحانه", "ناهار", "روتین عصر", "شام", "آرامش عصرگاهی", "خواب")

    ScreenColumn {
        GradientHeader("پروفایل", "اطلاعات شما فقط روی همین گوشی ذخیره می‌شود.")

        SoftCard {
            OutlinedTextField(name, { name = it }, label = { Text("نام") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(male, { male = true }, label = { Text("مرد") })
                FilterChip(!male, { male = false }, label = { Text("زن") })
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(age, { age = it }, label = { Text("سن") }, singleLine = true, keyboardOptions = num, modifier = Modifier.weight(1f))
                OutlinedTextField(height, { height = it }, label = { Text("قد (سانتی‌متر)") }, singleLine = true, keyboardOptions = num, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(weight, { weight = it }, label = { Text("وزن فعلی") }, singleLine = true, keyboardOptions = dec, modifier = Modifier.weight(1f))
                OutlinedTextField(target, { target = it }, label = { Text("وزن هدف") }, singleLine = true, keyboardOptions = dec, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(walk, { walk = it }, label = { Text("پیاده‌روی (دقیقه)") }, singleLine = true, keyboardOptions = num, modifier = Modifier.weight(1f))
                OutlinedTextField(brk, { brk = it }, label = { Text("وقفه هر … دقیقه") }, singleLine = true, keyboardOptions = num, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                notes, { notes = it }, label = { Text("حساسیت‌ها و ترجیحات غذایی") },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        SectionTitle("زمان یادآورها")
        SoftCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("یادآورها فعال باشند", Modifier.weight(1f))
                Switch(p.remindersEnabled, { v -> vm.updateProfile { it.copy(remindersEnabled = v) } })
            }
            labels.forEachIndexed { i, l ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(l, Modifier.weight(1f))
                    TextButton(onClick = {
                        TimePickerDialog(ctx, { _, h, m ->
                            times = times.toMutableList().also { it[i] = h * 60 + m }
                        }, times[i] / 60, times[i] % 60, true).show()
                    }) { Text(Schedule.clock(times[i])) }
                }
            }
        }

        SectionTitle("نمایش")
        SoftCard {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(p.themeMode == 0, { vm.updateProfile { it.copy(themeMode = 0) } }, label = { Text("خودکار") })
                FilterChip(p.themeMode == 1, { vm.updateProfile { it.copy(themeMode = 1) } }, label = { Text("روشن") })
                FilterChip(p.themeMode == 2, { vm.updateProfile { it.copy(themeMode = 2) } }, label = { Text("تیره") })
            }
        }

        SectionTitle("ایمنی")
        SoftCard(container = cs.secondaryContainer) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("فیزیوتراپیست من حرکات قفل‌شده را تأیید کرده است", Modifier.weight(1f))
                Switch(p.physioApproved, { v -> vm.updateProfile { it.copy(physioApproved = v) } })
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "فقط در صورتی روشن کنید که متخصص شما آن حرکات را برایتان تأیید کرده باشد.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        SoftCard(container = cs.errorContainer) {
            Text("هشدار", fontWeight = FontWeight.Bold)
            Text(
                "این برنامه جایگزین پزشک یا فیزیوتراپیست نیست. با بی‌اختیاری ادرار یا مدفوع، بی‌حسی ناحیهٔ بین پاها یا ضعف سریع‌پیشرونده پا فوراً به اورژانس مراجعه کنید. " +
                    "با درد ورزش نکنید.",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Button(
            onClick = {
                val newWeight = weight.replace('٫', '.').toFloatOrNull() ?: p.weightKg
                val newTarget = target.replace('٫', '.').toFloatOrNull() ?: p.targetKg
                vm.updateProfile {
                    it.copy(
                        name = name.trim(),
                        age = age.toIntOrNull()?.coerceIn(10, 100) ?: it.age,
                        male = male,
                        heightCm = height.toIntOrNull()?.coerceIn(100, 230) ?: it.heightCm,
                        weightKg = newWeight.coerceIn(30f, 300f),
                        targetKg = newTarget.coerceIn(30f, 300f),
                        walkMinutes = walk.toIntOrNull()?.coerceIn(1, 60) ?: it.walkMinutes,
                        breakEveryMin = brk.toIntOrNull()?.coerceIn(15, 180) ?: it.breakEveryMin,
                        foodNotes = notes.trim(),
                        times = times,
                    )
                }
                if (newWeight != p.weightKg && newWeight in 30f..300f) vm.addWeight(newWeight)
                saved = true
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("ذخیره") }
        if (saved) Text("ذخیره شد ✓", style = MaterialTheme.typography.bodySmall)
    }
}

// ================= Assistant =================

private data class Msg(val fromUser: Boolean, val text: String)

@Composable
fun AssistantScreen(vm: MainVM, nav: NavHostController) {
    val p by vm.profile.collectAsState()
    val weights by vm.weights.collectAsState()
    val log by vm.log.collectAsState()
    val cs = MaterialTheme.colorScheme
    val msgs = remember {
        mutableStateListOf(Msg(false, "سلام! من دستیار آفلاین تندرستی هستم. دربارهٔ حرکات ملایم، جایگزین‌های غذایی و گزارش پیشرفت می‌توانم کمک کنم. تشخیص بیماری یا تجویز دارو کار من نیست."))
    }
    var input by remember { mutableStateOf("") }
    val state = rememberLazyListState()
    LaunchedEffect(msgs.size) { state.animateScrollToItem(msgs.size - 1) }

    fun send(q: String) {
        if (q.isBlank()) return
        val current = weights.lastOrNull()?.kg ?: p.weightKg
        val t = Nutrition.targets(p, current, weights)
        msgs.add(Msg(true, q.trim()))
        msgs.add(Msg(false, Assistant.reply(q, SafetyEngine.assess(log), t, current, p.targetKg)))
        input = ""
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "بازگشت") }
            Text("دستیار تندرستی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        LazyColumn(Modifier.weight(1f), state = state, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(msgs) { m ->
                Box(Modifier.fillMaxWidth(), contentAlignment = if (m.fromUser) Alignment.CenterStart else Alignment.CenterEnd) {
                    Text(
                        m.text,
                        Modifier.widthIn(max = 300.dp).clip(RoundedCornerShape(18.dp))
                            .background(if (m.fromUser) cs.primaryContainer else cs.surface).padding(12.dp),
                    )
                }
            }
        }
        Row(Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("جایگزین شام", "پیاده‌روی چقدر؟", "درد دارم").forEach { s ->
                FilterChip(false, { send(s) }, label = { Text(s) })
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(input, { input = it }, Modifier.weight(1f), placeholder = { Text("سؤال خود را بنویسید") })
            IconButton(onClick = { send(input) }) { Icon(Icons.Filled.Send, "ارسال") }
        }
    }
}
