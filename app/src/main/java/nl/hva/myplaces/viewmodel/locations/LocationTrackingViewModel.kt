package nl.hva.myplaces.viewmodel.locations

import android.Manifest
import android.content.Context
import android.location.Location
import androidx.annotation.RequiresPermission
import androidx.lifecycle.ViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/**
 * Distance calculation based on current location and another location
 * Location tracking in the background
 * Routing
 */

@HiltViewModel
class LocationTrackingViewModel @Inject constructor(
    @ApplicationContext private val context: Context
): ViewModel() {

    private val fusedClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val _userLocation = MutableStateFlow<LatLng?>(null)
    val userLocation: StateFlow<LatLng?> = _userLocation

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun fetchLastKnownLocation() {
        fusedClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                _userLocation.value = LatLng(it.latitude, it.longitude)
            }
        }
    }

    fun distanceTo(
        userLatLng: LatLng,
        targetLatLng: LatLng
    ): Float {
        val results = FloatArray(1)
        Location.distanceBetween(
            userLatLng.latitude,
            userLatLng.longitude,
            targetLatLng.latitude,
            targetLatLng.longitude,
            results
        )
        return results[0]
    }

}