package id.co.suskacoffee.kopikas.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DriverLocationTracker @Inject constructor(
    @ApplicationContext context: Context
) {
    private val locationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private var activeCallback: LocationCallback? = null

    @SuppressLint("MissingPermission")
    fun start(
        onLocation: (Location) -> Unit,
        onStarted: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        if (activeCallback != null) {
            onStarted()
            return
        }

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            LOCATION_INTERVAL_MILLIS
        )
            .setMinUpdateDistanceMeters(MIN_DISTANCE_METERS)
            .setWaitForAccurateLocation(false)
            .build()
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let(onLocation)
            }
        }
        activeCallback = callback

        try {
            locationClient.requestLocationUpdates(
                request,
                callback,
                Looper.getMainLooper()
            )
                .addOnSuccessListener {
                    if (activeCallback === callback) onStarted()
                }
                .addOnFailureListener { exception ->
                    if (activeCallback === callback) activeCallback = null
                    onFailure(exception)
                }
        } catch (exception: SecurityException) {
            activeCallback = null
            onFailure(exception)
        }
    }

    fun stop(onFailure: (Exception) -> Unit = {}) {
        val callback = activeCallback ?: return
        activeCallback = null
        locationClient.removeLocationUpdates(callback)
            .addOnFailureListener(onFailure)
    }

    private companion object {
        const val LOCATION_INTERVAL_MILLIS = 15_000L
        const val MIN_DISTANCE_METERS = 5f
    }
}
