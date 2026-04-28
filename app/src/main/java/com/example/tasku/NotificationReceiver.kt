package com.example.tasku

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val judul = intent.getStringExtra("JUDUL_KEGIATAN") ?: "Kegiatan Tasku"
        val channelId = "tasku_notification_channel"

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // --- MENGGUNAKAN NADA DERING CUSTOM DARI FOLDER RAW ---
        val soundUri = Uri.parse("android.resource://" + context.packageName + "/" + R.raw.nadadering)

        // Membuat Channel untuk Android Oreo (8.0) ke atas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Tasku Reminder", NotificationManager.IMPORTANCE_HIGH)

            // Tambahkan AudioAttributes agar suara tidak diblokir oleh sistem
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()

            channel.setSound(soundUri, audioAttributes)
            notificationManager.createNotificationChannel(channel)
        }

        // Membangun bentuk Notifikasi
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.notifications) // Pastikan R.drawable.notifications ini benar ada di foldermu
            .setContentTitle("Pengingat Kegiatan")
            .setContentText("Kegiatan '$judul' akan dimulai 5 menit lagi!")
            .setPriority(NotificationCompat.PRIORITY_HIGH) // Agar muncul melayang (Heads-up)
            .setSound(soundUri)
            .setAutoCancel(true) // Notifikasi hilang otomatis kalau diklik user
            .build()

        // Tembakkan notifikasinya!
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}