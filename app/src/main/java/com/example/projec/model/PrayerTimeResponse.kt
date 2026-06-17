package com.example.projec.model

data class PrayerTimeResponse(
    val code: Int,
    val status: String,
    val data: PrayerTimeData
)

data class PrayerTimeData(
    val timings: PrayerTimings
)

data class PrayerTimings(
    val Fajr: String,
    val Dhuhr: String,
    val Asr: String,
    val Maghrib: String,
    val Isha: String
)
