package ir.healthylife.companion

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object Notifier {
    const val CHANNEL = "hlc_reminders"

    fun createChannel(c: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = c.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(CHANNEL, "یادآورهای روزانه", NotificationManager.IMPORTANCE_DEFAULT))
        }
    }

    fun show(c: Context, id: Int, title: String, text: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val pi = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(c, CHANNEL)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .build()
        NotificationManagerCompat.from(c).notify(id, n)
    }
}

object Reminders {
    fun schedule(c: Context) {
        val req = PeriodicWorkRequestBuilder<ReminderWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(c).enqueueUniquePeriodicWork("hlc_reminders", ExistingPeriodicWorkPolicy.UPDATE, req)
    }
}

/**
 * Runs about every 15 minutes (Android may delay it in battery-saving mode) and fires
 * schedule reminders plus "stand up and move" breaks during waking hours.
 */
class ReminderWorker(c: Context, p: WorkerParameters) : CoroutineWorker(c, p) {
    override suspend fun doWork(): Result {
        val ctx = applicationContext
        val prof = ProfileRepo(ctx).profile.first()
        if (!prof.remindersEnabled) return Result.success()
        val now = LocalTime.now()
        val m = now.hour * 60 + now.minute
        val prefs = ctx.getSharedPreferences("fired", Context.MODE_PRIVATE)
        val day = LocalDate.now().toString()

        fun fireOnce(key: String, id: Int, title: String, body: String) {
            val k = "$day|$key"
            if (prefs.getBoolean(k, false)) return
            prefs.edit().clear().putBoolean(k, true).apply()
            Notifier.show(ctx, id, title, body)
        }

        Schedule.items(prof).forEach {
            if (m >= it.minute && m < it.minute + 15) fireOnce(it.id, it.id.hashCode(), it.title, it.body)
        }
        // sitting-break reminder between 08:00 and 21:00
        if (m in 480..1260 && prof.breakEveryMin >= 15) {
            val slot = (m - 480) / prof.breakEveryMin
            if ((m - 480) % prof.breakEveryMin < 15) {
                fireOnce("break$slot", 9001, "وقت حرکت کوتاه", "چند لحظه بایستید و آرام قدم بزنید. اگر درد داشتید، فقط بنشینید و نفس عمیق بکشید.")
            }
        }
        return Result.success()
    }
}
