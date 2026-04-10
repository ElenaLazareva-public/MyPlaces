package nl.hva.myplaces.data

import com.google.android.gms.maps.model.LatLng
import java.util.Locale

fun Location.toLatLng(): LatLng? {
    val parts = coordinates.split(",")
    val lat = parts.getOrNull(0)?.toDoubleOrNull()
    val lng = parts.getOrNull(1)?.toDoubleOrNull()
    return if (lat != null && lng != null) LatLng(lat, lng) else null
}

fun Float.toKmString(): String =
    String.format(Locale.getDefault(), "%.1f km away", this / 1000.0)