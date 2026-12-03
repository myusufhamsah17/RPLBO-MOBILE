package id.co.suskacoffee.kopikas.domain.repository

import id.co.suskacoffee.kopikas.data.remote.api.PrayerResponse
import id.co.suskacoffee.kopikas.data.remote.api.PrayerApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrayerRepository @Inject constructor(
    private val prayerApi: PrayerApi
) {
    suspend fun getPrayerTimes(city: String, country: String): Result<PrayerResponse> {
        return try {
            val response = prayerApi.getTimings(city, country)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
