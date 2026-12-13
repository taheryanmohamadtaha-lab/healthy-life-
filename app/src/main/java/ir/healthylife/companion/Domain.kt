package ir.healthylife.companion

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// ---------- Persian helpers ----------

fun String.fa(): String = map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")
fun Int.fa(): String = toString().fa()
fun Float.fa1(): String = String.format(java.util.Locale.US, "%.1f", this).fa().replace('.', '٫')

object Jalali {
    val months = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )

    fun convert(d: LocalDate): Triple<Int, Int, Int> {
        val gy = d.year
        val gm = d.monthValue
        val gd = d.dayOfMonth
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
        val jd = 1 + if (days < 186) days % 31 else (days - 186) % 30
        return Triple(jy, jm, jd)
    }

    fun weekday(d: LocalDate): String = when (d.dayOfWeek) {
        DayOfWeek.SATURDAY -> "شنبه"
        DayOfWeek.SUNDAY -> "یکشنبه"
        DayOfWeek.MONDAY -> "دوشنبه"
        DayOfWeek.TUESDAY -> "سه‌شنبه"
        DayOfWeek.WEDNESDAY -> "چهارشنبه"
        DayOfWeek.THURSDAY -> "پنجشنبه"
        DayOfWeek.FRIDAY -> "جمعه"
    }

    fun format(d: LocalDate): String {
        val (y, m, dd) = convert(d)
        return "${weekday(d)} ${dd.fa()} ${months[m - 1]} ${y.fa()}"
    }

    fun short(d: LocalDate): String {
        val (_, m, dd) = convert(d)
        return "${dd.fa()} ${months[m - 1]}"
    }
}

// ---------- Safety engine ----------

enum class Level { OK, CAUTION, REDUCE, STOP, EMERGENCY }

data class Advice(val level: Level, val title: String, val message: String, val walkFactor: Double)

object SafetyEngine {
    /**
     * Rules are intentionally conservative. The engine can only keep or REDUCE activity,
     * it never increases it automatically.
     */
    fun assess(l: DailyLog?): Advice {
        if (l == null || !l.checkedIn) return Advice(Level.OK, "", "", 1.0)
        return when {
            l.redFlag -> Advice(
                Level.EMERGENCY, "نیاز به بررسی پزشکی فوری",
                "تغییر جدید در کنترل ادرار یا مدفوع، بی‌حسی ناحیهٔ زین‌مانند (بین پاها) یا ضعف سریع‌پیشرونده پا می‌تواند نشانهٔ وضعیت اورژانسی باشد. " +
                    "فوراً به اورژانس یا پزشک مراجعه کنید. امروز هیچ تمرینی انجام ندهید.",
                0.0,
            )
            l.weakness || l.numbness -> Advice(
                Level.STOP, "علائم عصبی جدید یا بدتر شده",
                "با توجه به بی‌حسی یا ضعف، امروز تحرک را بالا نبرید. بهتر است در اولین فرصت با پزشک یا فیزیوتراپیست خود مشورت کنید.",
                0.0,
            )
            l.worseAfterActivity || l.legPain >= 7 || l.backPain >= 8 -> Advice(
                Level.STOP, "درد زیاد است",
                "امروز فقط استراحت و تنفس آرام. از ورزش کردن با وجود درد پرهیز کنید. اگر درد ادامه داشت به پزشک مراجعه کنید.",
                0.0,
            )
            l.legPain >= 4 || l.backPain >= 6 -> Advice(
                Level.REDUCE, "امروز سبک‌تر حرکت کنید",
                "مدت پیاده‌روی نصف شده است. با کوچک‌ترین افزایش درد بایستید و استراحت کنید.",
                0.5,
            )
            l.backPain >= 3 || l.legPain >= 2 -> Advice(
                Level.CAUTION, "با احتیاط",
                "مدت پیاده‌روی کمی کوتاه‌تر شده است. به بدن خود گوش بدهید.",
                0.75,
            )
            else -> Advice(Level.OK, "", "", 1.0)
        }
    }

    fun walkMinutes(base: Int, a: Advice): Int = (base * a.walkFactor).roundToInt()
}

// ---------- Exercises ----------

data class Exercise(
    val id: String,
    val title: String,
    val emoji: String,
    val minutes: Int,
    val steps: List<String>,
    val caution: String,
    val needsClinician: Boolean = false,
)

object Exercises {
    val all = listOf(
        Exercise(
            "breathing", "تنفس شکمی آرام", "🌬️", 5,
            listOf(
                "در وضعیت راحت دراز بکشید یا نیمه‌نشسته تکیه بدهید؛ در صورت راحتی، زیر زانوها بالش بگذارید.",
                "یک دست را روی شکم بگذارید.",
                "حدود ۴ ثانیه از بینی دم بگیرید و بگذارید شکم آرام بالا بیاید.",
                "حدود ۶ ثانیه آرام و بدون فشار بازدم کنید.",
                "کمر را به‌زور صاف یا قوس‌دار نکنید؛ فقط آرام نفس بکشید.",
            ),
            "اگر در این وضعیت درد پا بیشتر شد، وضعیت را عوض کنید یا ادامه ندهید.",
        ),
        Exercise(
            "walk", "پیاده‌روی آرام", "🚶", 10,
            listOf(
                "با کفش راحت روی سطح صاف شروع کنید.",
                "با سرعتی قدم بزنید که بتوانید راحت صحبت کنید.",
                "قامت را بلند و شانه‌ها را آزاد نگه دارید؛ به جلو خم نشوید.",
                "اگر درد کمر یا پا بیشتر شد، همان‌جا بایستید یا بنشینید و ادامه ندهید.",
                "مدت را فقط با توجه به تحمل خودتان تنظیم کنید؛ عجله‌ای برای افزایش نیست.",
            ),
            "با درد، بی‌حسی یا ضعف پا پیاده‌روی را متوقف کنید.",
        ),
        Exercise(
            "ankle", "حرکت مچ پا (نشسته)", "🦶", 3,
            listOf(
                "روی صندلی با پشتی بنشینید و پاها را روی زمین بگذارید.",
                "نوک پاها را آرام بالا بیاورید و پایین بگذارید؛ حدود ۱۰ بار.",
                "مچ هر پا را آرام و کوچک بچرخانید؛ ۵ بار در هر جهت.",
                "کمر را خم نکنید و به جلو نروید.",
            ),
            "حرکت باید بدون درد باشد.",
        ),
        Exercise(
            "posture", "ایستادن و تنظیم وضعیت", "🧍", 2,
            listOf(
                "کنار دیوار بایستید، پاشنه‌ها کمی از دیوار فاصله داشته باشند.",
                "سر را بلند، شانه‌ها را آزاد و زانوها را کمی نرم نگه دارید.",
                "کمر را بیش از حد قوس ندهید و به جلو خم نشوید.",
                "۳۰ ثانیه آرام نفس بکشید، سپس چند قدم راه بروید.",
            ),
            "با افزایش درد پا بنشینید یا دراز بکشید.",
        ),
        Exercise(
            "rest", "استراحت با پای بالا", "🛋️", 5,
            listOf(
                "به پشت دراز بکشید و ساق پاها را روی صندلی یا چند بالش بگذارید، طوری که زانو و ران حدود ۹۰ درجه باشند.",
                "بازوها کنار بدن آزاد باشند؛ آرام نفس بکشید.",
                "اگر این وضعیت راحت نبود، به پهلو با بالش بین زانوها استراحت کنید.",
            ),
            "اگر درد پا بیشتر شد، این حرکت را کنار بگذارید.",
        ),
        // Locked until a physiotherapist approves
        Exercise("catcamel", "گربه–شتر (چهار‌دست‌وپا)", "🐈", 3, listOf("نیازمند ارزیابی فیزیوتراپیست"), "خم و راست‌کردن ستون فقرات ممکن است برای دیسک مناسب نباشد.", true),
        Exercise("birddog", "پرندهٔ شکاری (Bird-dog)", "🐕", 3, listOf("نیازمند ارزیابی فیزیوتراپیست"), "نیاز به کنترل دقیق ستون فقرات.", true),
        Exercise("bridge", "پل لگن", "🌉", 3, listOf("نیازمند ارزیابی فیزیوتراپیست"), "فقط پس از تأیید فیزیوتراپیست.", true),
        Exercise("stretch", "کشش‌های عمومی", "🤸", 5, listOf("نیازمند ارزیابی فیزیوتراپیست"), "کشش عمومی به‌صورت خودکار تجویز نمی‌شود.", true),
        Exercise("core", "تقویت عضلات مرکزی بدن", "💪", 5, listOf("نیازمند ارزیابی فیزیوتراپیست"), "حرکات شکم شدید ممنوع است.", true),
    )

    fun byId(id: String) = all.firstOrNull { it.id == id }
    fun unlocked(approved: Boolean) = all.filter { !it.needsClinician || approved }

    fun planFor(a: Advice): List<String> = when (a.level) {
        Level.EMERGENCY -> emptyList()
        Level.STOP -> listOf("breathing", "rest")
        Level.REDUCE -> listOf("breathing", "ankle", "walk", "rest")
        else -> listOf("breathing", "walk", "ankle", "posture", "rest")
    }
}

// ---------- Schedule ----------

data class ScheduleItem(val id: String, val title: String, val body: String, val minute: Int)

object Schedule {
    private val defs = listOf(
        Triple("morning", "روتین صبحگاهی", "یک لیوان آب بنوشید و چند نفس آرام بکشید."),
        Triple("move", "تحرک ملایم", "وقت حرکت‌های آرام امروز است؛ اول وضعیت درد را ثبت کنید."),
        Triple("breakfast", "صبحانه", "صبحانهٔ سبک و مفید را فراموش نکنید."),
        Triple("lunch", "ناهار", "ناهار را با سالاد شروع کنید و حجم برنج را کنترل کنید."),
        Triple("afternoon", "روتین عصر", "چند دقیقه بایستید، قدم بزنید و آب بنوشید."),
        Triple("dinner", "شام", "شام سبک‌تر بخورید و دیر نکنید."),
        Triple("relax", "آرامش عصرگاهی", "چند دقیقه تنفس آرام و استراحت."),
        Triple("sleep", "یادآور خواب", "وقت آماده‌شدن برای خواب راحت است."),
    )

    fun items(p: Profile): List<ScheduleItem> =
        defs.mapIndexed { i, d -> ScheduleItem(d.first, d.second, d.third, p.times.getOrElse(i) { DEFAULT_TIMES[i] }) }
            .sortedBy { it.minute }

    fun next(p: Profile, nowMinute: Int): ScheduleItem {
        val l = items(p)
        return l.firstOrNull { it.minute > nowMinute } ?: l.first()
    }

    fun clock(minute: Int): String = "${(minute / 60).toString().padStart(2, '0')}:${(minute % 60).toString().padStart(2, '0')}".fa()
}

// ---------- Nutrition ----------

data class Targets(val kcal: Int, val protein: Int, val carbs: Int, val fat: Int)

data class Dish(
    val name: String,
    val portion: String,
    val kcal: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val ingredients: List<String>,
    val swap: String,
)

val MEALS = listOf("صبحانه", "ناهار", "شام", "میان‌وعده")

object Nutrition {
    fun bmr(male: Boolean, kg: Float, cm: Int, age: Int): Double =
        10.0 * kg + 6.25 * cm - 5.0 * age + if (male) 5 else -161

    fun bmi(kg: Float, cm: Int): Float {
        val m = cm / 100f
        return kg / (m * m)
    }

    fun bmiLabel(b: Float) = when {
        b < 18.5f -> "کم‌وزن"
        b < 25f -> "طبیعی"
        b < 30f -> "اضافه‌وزن"
        else -> "چاقی"
    }

    /** kg per week (negative = losing) over the last ~3 weeks, or null if not enough data */
    fun weeklyRate(weights: List<WeightEntry>, today: LocalDate = LocalDate.now()): Float? {
        val recent = weights.filter { ChronoUnit.DAYS.between(LocalDate.parse(it.date), today) <= 21 }.sortedBy { it.date }
        if (recent.size < 2) return null
        val days = ChronoUnit.DAYS.between(LocalDate.parse(recent.first().date), LocalDate.parse(recent.last().date))
        if (days < 10) return null
        return (recent.last().kg - recent.first().kg) / (days / 7f)
    }

    /** Conservative target: about 400 kcal below maintenance, gently adjusted by the recent trend. */
    fun targets(p: Profile, currentKg: Float, weights: List<WeightEntry>, today: LocalDate = LocalDate.now()): Targets {
        val tdee = bmr(p.male, currentKg, p.heightCm, p.age) * 1.2
        var kcal = if (currentKg > p.targetKg) tdee - 400 else tdee
        val rate = weeklyRate(weights, today)
        if (rate != null && currentKg > p.targetKg) {
            if (rate > -0.15f) kcal -= 100      // not losing: small trim
            if (rate < -1.0f) kcal += 150       // losing too fast: eat a bit more
        }
        val floor = if (p.male) 1500.0 else 1200.0
        kcal = max(floor, min(kcal, tdee))
        val k = kcal.roundToInt()
        val protein = (1.2f * min(currentKg, max(p.targetKg, 1f))).roundToInt()
        val fat = (k * 0.30 / 9).roundToInt()
        val carbs = max(0, ((k - protein * 4 - fat * 9) / 4.0).roundToInt())
        return Targets(k, protein, carbs, fat)
    }

    fun totals(foods: List<FoodEntry>) = Targets(
        foods.sumOf { it.kcal }, foods.sumOf { it.protein }, foods.sumOf { it.carbs }, foods.sumOf { it.fat },
    )

    private val breakfast = listOf(
        Dish("املت سبزی با نان سنگک کوچک", "۲ تخم‌مرغ + سبزی + ۱ کف‌دست نان", 340, 18, 30, 16, listOf("تخم‌مرغ", "سبزی خوردن", "نان سنگک", "گوجه"), "نان و پنیر کم‌چرب با خیار و گردو"),
        Dish("نان و پنیر کم‌چرب با خیار و گوجه", "۱ کف‌دست نان + ۴۰ گرم پنیر + سبزی", 300, 14, 38, 9, listOf("نان سنگک", "پنیر کم‌چرب", "خیار", "گوجه", "سبزی خوردن"), "املت سبزی"),
        Dish("شیر و جو دوسر با میوه", "۱ لیوان شیر کم‌چرب + ۴ قاشق جو دوسر + نصف موز", 320, 14, 48, 8, listOf("شیر کم‌چرب", "جو دوسر", "موز"), "ماست و میوه"),
        Dish("عدسی سبک با نان", "۱ کاسه کوچک + ۱ کف‌دست نان", 340, 16, 52, 6, listOf("عدس", "پیاز", "نان سنگک", "لیمو"), "نان و پنیر و سبزی"),
    )
    private val lunch = listOf(
        Dish("کباب کوبیده کوچک با سالاد", "۱ سیخ + ۱ کفگیر برنج + سالاد + ۱ ظرف ماست", 600, 32, 60, 24, listOf("گوشت چرخ‌کرده کم‌چرب", "برنج", "گوجه", "خیار", "ماست کم‌چرب"), "جوجه‌کباب بدون پوست"),
        Dish("خورشت کرفس کم‌روغن", "۱ ملاقه خورشت + ۱ کفگیر برنج + سالاد", 550, 28, 58, 20, listOf("کرفس", "گوشت کم‌چرب", "برنج", "نعناع", "سبزی خوردن"), "خورشت قورمه‌سبزی کم‌روغن"),
        Dish("جوجه‌کباب بدون پوست با سبزی تنوری", "۱۵۰ گرم مرغ + نیم‌کفگیر برنج + سبزیجات", 520, 40, 45, 16, listOf("سینه مرغ", "برنج", "کدو", "گوجه", "فلفل دلمه"), "ماهی تنوری"),
        Dish("آش رشتهٔ سبک با سالاد", "۱ کاسه + ۱ قاشق کشک + سالاد", 480, 22, 62, 14, listOf("حبوبات", "سبزی آش", "رشته", "ماست کم‌چرب"), "عدس‌پلوی سبک با ماست"),
        Dish("قورمه‌سبزی کم‌روغن", "۱ ملاقه + ۱ کفگیر برنج + سالاد", 560, 26, 60, 20, listOf("سبزی قورمه", "لوبیا قرمز", "گوشت کم‌چرب", "برنج", "لیمو عمانی"), "خورشت کرفس"),
    )
    private val dinner = listOf(
        Dish("سوپ جو با مرغ", "۱ کاسه بزرگ", 380, 26, 40, 9, listOf("جو پوست‌کنده", "سینه مرغ", "هویج", "کرفس", "پیاز"), "کوکو سبزی تنوری"),
        Dish("کوکو سبزی تنوری با ماست و سالاد", "۲ تکه + ۱ ظرف ماست + سالاد", 360, 18, 20, 20, listOf("سبزی کوکو", "تخم‌مرغ", "گردو", "ماست کم‌چرب", "خیار"), "سوپ جو"),
        Dish("ماهی تنوری با سبزیجات", "۱۵۰ گرم ماهی + سبزیجات بخارپز", 420, 35, 22, 20, listOf("ماهی", "کدو", "هویج", "لیمو"), "سینه مرغ گریل"),
        Dish("عدسی با سالاد", "۱ کاسه + سالاد کاهو", 350, 18, 50, 7, listOf("عدس", "پیاز", "کاهو", "خیار", "لیمو"), "املت سبزی سبک"),
    )
    private val snacks = listOf(
        Dish("یک سیب", "۱ عدد متوسط", 80, 0, 21, 0, listOf("سیب"), "یک پرتقال"),
        Dish("مغز بادام یا گردو", "حدود ۱۵ گرم (یک مشت کوچک)", 90, 3, 3, 8, listOf("گردو", "بادام"), "یک ظرف ماست"),
        Dish("ماست کم‌چرب", "۱ ظرف کوچک", 100, 7, 10, 3, listOf("ماست کم‌چرب"), "یک لیوان دوغ بدون نمک اضافه"),
        Dish("خیار و هویج", "۱ ظرف", 45, 1, 10, 0, listOf("خیار", "هویج"), "میوهٔ فصل"),
        Dish("میوهٔ فصل", "۱ مشت یا ۱ عدد کوچک", 70, 1, 17, 0, listOf("میوهٔ فصل"), "خیار و هویج"),
    )

    fun planFor(day: LocalDate): Map<String, List<Dish>> {
        val i = day.toEpochDay().toInt()
        fun <T> pick(l: List<T>, k: Int) = l[Math.floorMod(k, l.size)]
        return linkedMapOf(
            "صبحانه" to listOf(pick(breakfast, i)),
            "ناهار" to listOf(pick(lunch, i)),
            "شام" to listOf(pick(dinner, i)),
            "میان‌وعده" to listOf(pick(snacks, i), pick(snacks, i + 2)),
        )
    }

    fun planKcal(plan: Map<String, List<Dish>>) = plan.values.flatten().sumOf { it.kcal }

    /** ingredient -> number of days (out of [days]) it is used */
    fun shoppingList(from: LocalDate, days: Int = 7): List<Pair<String, Int>> {
        val counts = linkedMapOf<String, Int>()
        for (d in 0 until days) {
            planFor(from.plusDays(d.toLong())).values.flatten().flatMap { it.ingredients }.distinct()
                .forEach { counts[it] = (counts[it] ?: 0) + 1 }
        }
        return counts.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }
}

// ---------- Progress helpers ----------

object Progress {
    private val quotes = listOf(
        "قدم‌های کوچک و پیوسته، بهتر از تلاش‌های ناگهانی است.",
        "امروز به بدنت مهربان باش؛ پیشرفت واقعی آرام و پایدار است.",
        "هر روزی که ثبت می‌کنی، یک قدم به هدفت نزدیک‌تری.",
        "کاهش وزن آهسته، ماندگارتر و برای کمر ایمن‌تر است.",
        "استراحت هم بخشی از برنامه است.",
    )

    fun quote(day: LocalDate) = quotes[Math.floorMod(day.toEpochDay().toInt(), quotes.size)]

    fun milestones(start: Float, target: Float): List<Float> {
        val out = mutableListOf<Float>()
        var m = start - 2.5f
        while (m > target + 0.01f) { out += m; m -= 2.5f }
        out += target
        return out
    }

    fun painSummary(logs: List<DailyLog>): String {
        val l = logs.filter { it.checkedIn }.take(7)
        if (l.size < 3) return "برای تحلیل الگوی درد، چند روز وضعیت خود را ثبت کنید."
        val back = l.map { it.backPain }.average()
        val leg = l.map { it.legPain }.average()
        val newer = l.take(l.size / 2).map { it.backPain + it.legPain }.average()
        val older = l.drop(l.size / 2).map { it.backPain + it.legPain }.average()
        val trend = when {
            newer > older + 1 -> "درد در روزهای اخیر بیشتر شده است؛ فعلاً شدت تحرک را بالا نبرید و اگر ادامه داشت با پزشک مشورت کنید."
            newer < older - 1 -> "روند درد رو به بهبود است؛ همچنان افزایش فعالیت را آهسته و با تأیید متخصص انجام دهید."
            else -> "روند درد تقریباً ثابت است."
        }
        return "میانگین درد کمر ${String.format(java.util.Locale.US, "%.1f", back).fa().replace('.', '٫')} و درد پا " +
            "${String.format(java.util.Locale.US, "%.1f", leg).fa().replace('.', '٫')} از ۱۰ در ${l.size.fa()} روز اخیر. $trend"
    }
}

// ---------- Offline assistant ----------

object Assistant {
    fun reply(q: String, advice: Advice, t: Targets, currentKg: Float, targetKg: Float): String {
        val s = q.trim()
        fun has(vararg w: String) = w.any { s.contains(it) }
        return when {
            has("تشخیص", "بیماری دارم", "دارو", "قرص", "آمپول", "تزریق", "جراحی", "عمل") ->
                "من نمی‌توانم بیماری را تشخیص بدهم، دارو تجویز کنم یا نظر پزشک را تغییر بدهم. برای این موضوع با پزشک یا فیزیوتراپیست خود صحبت کنید."
            has("بی‌حسی", "بی حسی", "ادرار", "مدفوع", "ضعف پا", "فلج") ->
                "بی‌حسی جدید، ضعف پا، یا تغییر در کنترل ادرار و مدفوع نیاز به بررسی پزشکی دارد. در صورت وجود ناحیهٔ زین‌مانند بی‌حس یا ضعف سریعاً بدتر شونده، فوراً به اورژانس مراجعه کنید."
            has("درد") ->
                "اگر درد کمر یا پا بیشتر شد، فعالیت را متوقف کنید و با درد ورزش نکنید. وضعیت امروز را در «ثبت وضعیت» وارد کنید تا برنامه سبک‌تر شود. " +
                    "اگر درد شدید یا طولانی شد، به پزشک مراجعه کنید."
            has("پیاده", "راه", "تحرک", "ورزش", "حرکت") ->
                "پیاده‌روی را با مدتی شروع کنید که درد را بیشتر نکند (مثلاً ۵ تا ۱۰ دقیقه) و فقط وقتی بدون افزایش درد راحت بود، خیلی آهسته زیادش کنید. " +
                    "حرکات کششی یا تقویتی خاص ستون فقرات را فقط پس از ارزیابی فیزیوتراپیست انجام دهید."
            has("جایگزین", "به جای", "بجای", "شام", "ناهار", "صبحانه", "غذا") ->
                "در صفحهٔ «تغذیه» زیر هر وعده یک جایگزین پیشنهادی هست. به‌طور کلی سبزی و حبوبات را بیشتر، برنج و نان را کنترل‌شده، و سرخ‌کردنی و شیرینی را کمتر کنید. " +
                    "هدف کالری امروز شما حدود ${t.kcal.fa()} کیلوکالری است."
            has("وزن", "کالری", "لاغر") ->
                "وزن فعلی ${currentKg.fa1()} و هدف ${targetKg.fa1()} کیلوگرم است. کاهش ایمن حدود نیم کیلو در هفته یا کمتر است؛ رژیم‌های سخت توصیه نمی‌شود."
            has("آب") -> "حدود ۸ لیوان آب در روز هدف خوبی است، مگر پزشک شما محدودیتی گفته باشد."
            has("گزارش", "پیشرفت") ->
                "گزارش هفتگی را در صفحهٔ «پیشرفت من» ببینید: وزن، تغذیه و الگوی درد آنجا خلاصه شده‌اند."
            else -> {
                val extra = if (advice.level != Level.OK) " ${advice.title}: ${advice.message}" else ""
                "می‌توانم دربارهٔ حرکات، جایگزین‌های غذایی و گزارش پیشرفت کمک کنم.$extra"
            }
        } + "\n\n(این دستیار جایگزین پزشک یا فیزیوتراپیست نیست.)"
    }
}
