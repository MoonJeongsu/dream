package com.moons.dream.push

object FcmConstants {
    /** Cloud Scheduler → Functions 가 매일 07:30 KST 로 보내는 토픽 */
    const val DAILY_TOPIC = "morning_dream"

    /** 로컬 AlarmManager 채널(dream_morning)과 분리 */
    const val CHANNEL_ID = "fcm_morning_dream"
    const val NOTIFICATION_ID = 3101

    const val EXTRA_OPEN_DREAM = "open_dream"
}
