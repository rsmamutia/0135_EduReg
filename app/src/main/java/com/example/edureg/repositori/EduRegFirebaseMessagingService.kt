package com.example.edureg.repositori

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.edureg.MainActivity
import com.example.edureg.R
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EduRegFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token diperbarui")
        sendTokenToServer(applicationContext, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: "EduReg PPDB"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: "Ada pembaruan pada pendaftaran Anda."

        showLocalNotification(applicationContext, title, body)
    }

    companion object {
        private const val TAG = "EduRegFCM"
        const val CHANNEL_ID = "edureg_status_channel"
        private const val CHANNEL_NAME = "Notifikasi PPDB EduReg"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Pembaruan status pendaftaran, pengumuman seleksi, dan pengingat PPDB."
                }
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.createNotificationChannel(channel)
            }
        }

        fun showLocalNotification(context: Context, title: String, body: String) {
            ensureChannel(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            NotificationManagerCompat.from(context).notify(
                (System.currentTimeMillis() and 0x7FFFFFFF).toInt(),
                notification
            )
        }

        fun sendTokenToServer(context: Context, token: String) {
            val app = context.applicationContext as? AplikasiEduReg ?: return
            if (app.container.sessionManager.getAccessToken().isNullOrBlank()) return
            CoroutineScope(Dispatchers.IO).launch {
                app.container.repositoryAuth.registerFcmToken(token)
            }
        }

        /**
         * Aman dipanggil meskipun google-services.json belum ditambahkan;
         * tidak akan crash jika Firebase belum terinisialisasi.
         */
        fun syncCurrentToken(context: Context) {
            ensureChannel(context)
            try {
                FirebaseMessaging.getInstance().token
                    .addOnSuccessListener { token ->
                        if (!token.isNullOrBlank()) {
                            sendTokenToServer(context, token)
                        }
                    }
                    .addOnFailureListener { err ->
                        Log.w(TAG, "Gagal mengambil token FCM: ${err.message}")
                    }
            } catch (e: Exception) {
                Log.i(TAG, "Firebase belum aktif (tambahkan app/google-services.json untuk FCM): ${e.message}")
            }
        }
    }
}
