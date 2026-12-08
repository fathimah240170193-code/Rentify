package com.rentify.app.worker

import android.Manifest
import android.annotation.SuppressLint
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
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.rentify.app.R
import com.rentify.app.model.Rental
import com.rentify.app.ui.main.MainActivity
import com.rentify.app.util.DateUtil
import java.util.concurrent.TimeUnit

/** Notifikasi lokal: mengingatkan penyewa satu hari sebelum barang harus dikembalikan. */
class ReturnReminderWorker(private val ctx: Context, params: WorkerParameters) : Worker(ctx, params) {

    @SuppressLint("MissingPermission")
    override fun doWork(): Result {
        val name = inputData.getString("item") ?: return Result.failure()
        if (!ctx.getSharedPreferences("settings", Context.MODE_PRIVATE).getBoolean("reminders", true)) return Result.success()
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return Result.success() // izin ditolak: aplikasi tetap berjalan normal

        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(CHANNEL, ctx.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_DEFAULT)
            ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
        val open = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_box)
            .setContentTitle(ctx.getString(R.string.notif_title))
            .setContentText(ctx.getString(R.string.notif_text, name))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(ctx).notify(name.hashCode(), n)
        return Result.success()
    }

    companion object {
        private const val CHANNEL = "return_reminder"

        fun schedule(ctx: Context, r: Rental) {
            val delay = DateUtil.reminderTime(r.endDate) - System.currentTimeMillis()
            if (delay <= 0) return
            val req = OneTimeWorkRequestBuilder<ReturnReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("item" to r.itemName))
                .build()
            WorkManager.getInstance(ctx).enqueueUniqueWork("return_${r.id}", ExistingWorkPolicy.REPLACE, req)
        }

        fun cancel(ctx: Context, rentalId: String) {
            WorkManager.getInstance(ctx).cancelUniqueWork("return_$rentalId")
        }
    }
}
