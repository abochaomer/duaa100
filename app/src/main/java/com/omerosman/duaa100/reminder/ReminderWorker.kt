package com.omerosman.duaa100.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.omerosman.duaa100.MainActivity
import com.omerosman.duaa100.R
import com.omerosman.duaa100.data.Arabic
import com.omerosman.duaa100.data.DuaRepository
import java.time.LocalDate

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        val nm = NotificationManagerCompat.from(ctx)
        if (!nm.areNotificationsEnabled()) return Result.success()

        val book = DuaRepository(ctx).book
        val dua = book.duaOfDay(LocalDate.now().toEpochDay())
        val text = Arabic.stripTashkeel(dua.text).replace(" * ", " ۞ ")

        val channelId = "daily_dua"
        val channel = NotificationChannel(
            channelId,
            ctx.getString(R.string.channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = ctx.getString(R.string.channel_desc) }
        ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val open = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_DUA_ID, dua.id)
        }
        val pi = PendingIntent.getActivity(
            ctx, dua.id, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val n = NotificationCompat.Builder(ctx, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFFF6C76B.toInt())
            .setContentTitle("دعاء اليوم 🤲")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS)
            != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return Result.success()
        try {
            nm.notify(1001, n)
        } catch (_: SecurityException) {
            // المستخدم سحب إذن الإشعارات
        }
        return Result.success()
    }
}
