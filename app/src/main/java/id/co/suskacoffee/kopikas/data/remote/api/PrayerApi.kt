package id.co.suskacoffee.kopikas.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query

data class PrayerResponse(
    val code: Int,
    val status: String,
    val data: PrayerData
)

data class PrayerData(
    val timings: PrayerTimings,
    val date: PrayerDate
)

data class PrayerTimings(
    val Fajr: String,
    val Dhuhr: String,
    val Asr: String,
    val Maghrib: String,
    val Isha: String
)

data class PrayerDate(
    val readable: String
)

interface PrayerApi {
    @GET("timingsByCity")
    suspend fun getTimings(
        @Query("city") city: String,
        @Query("country") country: String,
        @Query("method") method: Int = 2
    ): PrayerResponse
}
