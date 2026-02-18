package com.example.bdc

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class BloodRequestMessagingService : FirebaseMessagingService() {
    private val TAG = "FCM_Service"

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "Message received from: ${remoteMessage.from}")

        // Handle data payload
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Data payload: ${remoteMessage.data}")
            val title = remoteMessage.data["title"] ?: "Blood Request Notification"
            val message = remoteMessage.data["message"] ?: "New blood request received"
            showPushNotification(title, message)
        }

        // Handle notification payload
        remoteMessage.notification?.let {
            Log.d(TAG, "Notification received: ${it.title} - ${it.body}")
            val title = it.title ?: "Blood Request Notification"
            val body = it.body ?: "New blood request received"
            showPushNotification(title, body)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "New FCM Token: $token")
        // This token is used to send push notifications to this device
        // You can save it to your server or database
        saveTokenToPreferences(token)
    }

    private fun showPushNotification(title: String, message: String) {
        try {
            val channelId = "blood_request_push_channel"
            
            // Create notification channel for Android 8+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    channelId,
                    "Blood Request Push Notifications",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifications for blood requests from server"
                    enableVibration(true)
                    enableLights(true)
                }
                val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.createNotificationChannel(channel)
            }

            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                addFlags(Intent.FLAG_FROM_BACKGROUND)
            }

            val pendingIntent = PendingIntent.getActivity(
                this,
                System.currentTimeMillis().toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setVibrate(longArrayOf(0, 300, 150, 300))
                .build()

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(
                System.currentTimeMillis().toInt(),
                notification
            )
            Log.d(TAG, "Notification shown: $title - $message")
        } catch (e: Exception) {
            Log.e(TAG, "Error showing notification: ${e.message}", e)
        }
    }

    private fun saveTokenToPreferences(token: String) {
        try {
            val sharedPref = getSharedPreferences("fcm_token", Context.MODE_PRIVATE)
            sharedPref.edit().putString("token", token).apply()
            Log.d(TAG, "Token saved to preferences")
        } catch (e: Exception) {
            Log.e(TAG, "Error saving token: ${e.message}", e)
        }
    }
}
