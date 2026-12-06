package com.qingyun.wendao.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.qingyun.wendao.R
import java.util.concurrent.TimeUnit

/**
 * 推播通知（WorkManager 排程）。離開 App 時依「上次結算時間戳 × 速率」算出事件發生時間，
 * 回到前景時取消。第一版排程「修為圓滿可突破」；丹藥煉成、作物成熟、遠征回來之後沿用同一機制。
 */
object Reminders {
    private const val CHANNEL = "cultivation"
    const val BOTTLENECK = "bottleneck"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(CHANNEL, "修煉提醒", NotificationManager.IMPORTANCE_DEFAULT))
        }
    }

    fun schedule(context: Context, tag: String, delayMs: Long, title: String, text: String) {
        val req = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMs.coerceAtLeast(0), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("title" to title, "text" to text, "id" to tag.hashCode()))
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(tag, ExistingWorkPolicy.REPLACE, req)
    }

    fun cancel(context: Context, tag: String) = WorkManager.getInstance(context).cancelUniqueWork(tag)

    fun canNotify(context: Context) = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    class ReminderWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
        override fun doWork(): Result {
            if (!canNotify(applicationContext)) return Result.success()
            ensureChannel(applicationContext)
            val n = NotificationCompat.Builder(applicationContext, CHANNEL)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(inputData.getString("title"))
                .setContentText(inputData.getString("text"))
                .setAutoCancel(true)
                .build()
            @Suppress("MissingPermission")
            NotificationManagerCompat.from(applicationContext).notify(inputData.getInt("id", 1), n)
            return Result.success()
        }
    }
}
