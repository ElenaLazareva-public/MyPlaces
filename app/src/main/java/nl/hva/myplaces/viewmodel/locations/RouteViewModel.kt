package nl.hva.myplaces.viewmodel.locations

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import nl.hva.myplaces.data.DirectionsApi

@HiltViewModel
class RouteViewModel @Inject constructor() : ViewModel() {

    private val _polylinePoints = MutableStateFlow<List<LatLng>>(emptyList())
    val polylinePoints: StateFlow<List<LatLng>> = _polylinePoints

    private val _distance = MutableStateFlow<String?>(null)
    val distance: StateFlow<String?> = _distance

    private val _duration = MutableStateFlow<String?>(null)
    val duration: StateFlow<String?> = _duration

    fun fetchRoute(
        origin: LatLng,
        destination: LatLng,
        apiKey: String
    ) {
        viewModelScope.launch {
            try {
                val response = DirectionsApi.service.getDirections(
                    origin = "${origin.latitude},${origin.longitude}",
                    destination = "${destination.latitude},${destination.longitude}",
                    apiKey = apiKey
                )

                Log.d("RouteViewModel", "Raw Directions API response: $response")

                val route = response.routes.firstOrNull() ?: return@launch

                val decoded = PolyUtil.decode(route.overview_polyline.points)
                _polylinePoints.value = decoded

                val leg = route.legs.first()
                _distance.value = leg.distance.text
                _duration.value = leg.duration.text

            } catch (e: Exception) {
                Log.e("RouteVM", "Failed to fetch route", e)
            }
        }
    }
}