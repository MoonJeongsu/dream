package com.moons.dream.push

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging

object FcmTopicManager {
    private const val TAG = "FcmTopicManager"

    fun subscribeDailyTopic() {
        FirebaseMessaging.getInstance()
            .subscribeToTopic(FcmConstants.DAILY_TOPIC)
            .addOnSuccessListener {
                Log.i(TAG, "Subscribed to ${FcmConstants.DAILY_TOPIC}")
            }
            .addOnFailureListener { error ->
                Log.w(TAG, "Failed to subscribe to ${FcmConstants.DAILY_TOPIC}", error)
            }
    }

    fun refreshTokenLog() {
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                Log.d(TAG, "FCM token ready (${token.take(12)}...)")
            }
            .addOnFailureListener { error ->
                Log.w(TAG, "Failed to fetch FCM token", error)
            }
    }
}
