package com.example.eurojacpot.ui.screens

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
import com.example.eurojacpot.MainActivity
import com.example.eurojacpot.R

private const val CHANNEL_ID = "prize_notifications"
private const val PREFS_NAME = "prize_notification_prefs"
private const val SHOWN_KEYS = "shown_keys"
private const val NOTIFICATION_ID = 1001

fun showPrizeNotification(context: Context, winningCount: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    val notificationManager = NotificationManagerCompat.from(context)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Premios de apuestas",
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(channel)
    }

    val message = if (winningCount == 1) {
        "Una de tus combinaciones verificadas tiene premio."
    } else {
        "Tienes $winningCount combinaciones verificadas con premio."
    }
    val contentIntent = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("Has tenido Suerte")
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(contentIntent)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(NOTIFICATION_ID, notification)
}

fun isPrizeNotificationShown(context: Context, key: String): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getStringSet(SHOWN_KEYS, emptySet<String>())
        ?.contains(key) == true
}

fun markPrizeNotificationsShown(context: Context, keys: List<String>) {
    if (keys.isEmpty()) return

    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val shownKeys = prefs.getStringSet(SHOWN_KEYS, emptySet<String>())
        ?.toMutableSet()
        ?: mutableSetOf()
    shownKeys.addAll(keys)
    prefs.edit().putStringSet(SHOWN_KEYS, shownKeys).apply()
}
