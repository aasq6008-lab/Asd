package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.example.model.CityLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

object GpsLocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(context: Context): Result<CityLocation> {
        return try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            val location = suspendCancellableCoroutine<android.location.Location?> { cont ->
                cont.invokeOnCancellation { cts.cancel() }
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            cont.resume(loc)
                        } else {
                            client.lastLocation
                                .addOnSuccessListener { last -> cont.resume(last) }
                                .addOnFailureListener { cont.resume(null) }
                        }
                    }
                    .addOnFailureListener {
                        client.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
            } ?: return Result.failure(IllegalStateException("تعذر تحديد الإحداثيات الحالية. تأكد من تفعيل خدمة الموقع."))

            val (cityName, countryName) = resolveCityCountryNames(
                context = context,
                latitude = location.latitude,
                longitude = location.longitude
            )

            val resolved = CityLocation(
                id = "gps_${location.latitude.toInt()}_${location.longitude.toInt()}",
                arabicName = cityName,
                countryArabic = countryName,
                latitude = location.latitude,
                longitude = location.longitude,
                timeZoneId = TimeZone.getDefault().id,
                isGps = true
            )
            Result.success(resolved)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private suspend fun resolveCityCountryNames(
        context: Context,
        latitude: Double,
        longitude: Double
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        try {
            if (!Geocoder.isPresent()) {
                return@withContext "موقعي الحالي" to formatCoords(latitude, longitude)
            }
            val geocoder = Geocoder(context, Locale("ar"))
            val address: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(latitude, longitude, 1) { list ->
                        cont.resume(list.firstOrNull())
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
            }

            val city = address?.locality
                ?: address?.subAdminArea
                ?: address?.adminArea
                ?: "موقعي الحالي"
            val country = address?.countryName ?: formatCoords(latitude, longitude)
            city to country
        } catch (_: Exception) {
            "موقعي الحالي" to formatCoords(latitude, longitude)
        }
    }

    private fun formatCoords(lat: Double, lon: Double): String =
        "%.2f°, %.2f°".format(Locale.US, lat, lon)
}
