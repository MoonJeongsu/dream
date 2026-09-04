package com.moons.dream.push

import android.app.PendingIntent
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.moons.dream.MainActivity
import com.moons.dream.R

/**
 * 포그라운드에서 FCM 수신 시 직접 표시.
 * 백그라운드/종료 상태는 시스템 트레이가 notification 페이로드를 표시하며,
 * 그때도 Functions 의 android.notification.channelId 가 [FcmConstants.CHANNEL_ID] 와
 * 일치해야 알림이 보인다.
 */
class DreamFirebaseMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        Log.d(TAG, "New FCM token (${token.take(12)}...)")
        FcmTopicManager.subscribeDailyTopic()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Log.d(TAG, "FCM received from=${message.from} data=${message.data}")

        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.fcm_fallback_title)
        val body = message.notification?.body
            ?: message.data["body"]
            ?: getString(R.string.fcm_fallback_body)

        showNotification(title, body)
    }

    private fun showNotification(title: String, body: String) {
        FcmNotificationHelper.ensureChannel(this)

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_DREAM, true)
            putExtra(FcmConstants.EXTRA_OPEN_DREAM, "true")
        }
        val contentIntent = PendingIntent.getActivity(
            this,
            FcmConstants.NOTIFICATION_ID,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, FcmConstants.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        try {
            NotificationManagerCompat.from(this)
                .notify(FcmConstants.NOTIFICATION_ID, notification)
        } catch (error: SecurityException) {
            Log.w(TAG, "Cannot post FCM notification (permission denied)", error)
        }
    }

    companion object {
        private const val TAG = "DreamFcmService"
    }
}
