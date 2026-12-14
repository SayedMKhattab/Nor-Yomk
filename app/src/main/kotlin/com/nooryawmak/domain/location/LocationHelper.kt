package com.nooryawmak.domain.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

data class ResolvedLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val timeZoneId: String,
    val isEgypt: Boolean
)

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchOneShotLocation(context: Context): ResolvedLocation? =
        suspendCancellableCoroutine { cont ->
            val client = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }

            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { location ->
                    if (location == null) {
                        cont.resume(null)
                        return@addOnSuccessListener
                    }
                    val lat = location.latitude
                    val lon = location.longitude
                    var city = "موقعي الحالي"
                    var isEgypt = lat in 22.0..31.7 && lon in 24.7..36.9

                    runCatching {
                        @Suppress("DEPRECATION")
                        val addresses = Geocoder(context, Locale("ar")).getFromLocation(lat, lon, 1)
                        val addr = addresses?.firstOrNull()
                        if (addr != null) {
                            val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                            val country = addr.countryName
                            city = listOfNotNull(locality, country).joinToString("، ")
                                .ifBlank { "موقعي الحالي" }
                            if (addr.countryCode.equals("EG", ignoreCase = true)) {
                                isEgypt = true
                            }
                        }
                    }

                    cont.resume(
                        ResolvedLocation(
                            latitude = lat,
                            longitude = lon,
                            cityName = city,
                            timeZoneId = TimeZone.getDefault().id,
                            isEgypt = isEgypt
                        )
                    )
                }
                .addOnFailureListener {
                    cont.resume(null)
                }
        }
}
