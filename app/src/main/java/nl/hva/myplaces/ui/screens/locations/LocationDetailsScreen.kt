package nl.hva.myplaces.ui.screens.locations

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import nl.hva.myplaces.data.toKmString
import nl.hva.myplaces.data.toLatLng
import nl.hva.myplaces.ui.components.StarRatingBar

import nl.hva.myplaces.viewmodel.locations.LocationTrackingViewModel
import nl.hva.myplaces.viewmodel.locations.LocationsViewModel
import nl.hva.myplaces.viewmodel.locations.RouteViewModel

@Composable
fun LocationDetailsScreen(
    navController: NavController,
    locationId: String
) {
    val locationsVM: LocationsViewModel = hiltViewModel()
    val locationTrackingVM: LocationTrackingViewModel = hiltViewModel()

    val locations by locationsVM.savedLocations.collectAsState()
    val userLocation by locationTrackingVM.userLocation.collectAsState()

    val userId = locationsVM.currentUserId

    LaunchedEffect(userId) {
        if (userId != null) {
            locationsVM.fetchLocations(userId)
            locationTrackingVM.fetchLastKnownLocation()
        }
    }

    val location = locations.firstOrNull { it.id == locationId }
    if (location == null || userLocation == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading location details…")
        }
        return
    }

    val destination = location.toLatLng()
    val distanceMeters = destination?.let {
        locationTrackingVM.distanceTo(userLocation!!, it)
    }
    val distanceText = distanceMeters?.toKmString() ?: "Distance unavailable"

    Log.d("LocationDetails", "Showing location: ${location.displayName}")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {

                location.photoUri?.let { uri ->
                    AsyncImage(
                        model = uri,
                        contentDescription = location.displayName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text(
                    text = location.displayName,
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    StarRatingBar(
                        maxStars = 5,
                        rating = location.rating,
                        onRatingChanged = {}
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = location.rating.toString())
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = location.description,
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                destination?.let {
                    LocationMapPreview(
                        destination = it,
                        userLocation = userLocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(text = distanceText)

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = { navController.popBackStack() }) {
                    Text("Back")
                }
            }
        }
    }
}

@Composable
 fun LocationMapPreview(
    destination: LatLng,
    userLocation: LatLng?,
    modifier: Modifier = Modifier,
    routeVM: RouteViewModel = hiltViewModel()
) {
    val polyline by routeVM.polylinePoints.collectAsState()

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(destination, 14f)
    }

    LaunchedEffect(userLocation, destination) {
        if (userLocation != null) {
            routeVM.fetchRoute(
                origin = userLocation,
                destination = destination,
                apiKey = "AIzaSyDrghvDwO1-IpfBdURk5XK1C8oPLfHIOTc"
            )
        }
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false,
                scrollGesturesEnabled = false,
                zoomGesturesEnabled = false
            ),
            properties = MapProperties(
                isMyLocationEnabled = userLocation != null
            )
        ) {
            Marker(
                state = MarkerState(destination),
                title = "Destination"
            )

//            userLocation?.let {
//                Marker(
//                    state = MarkerState(it),
//                    title = "You"
//                )
//            }

            if (polyline.isNotEmpty()) {
                Polyline(
                    points = polyline,
                    color = MaterialTheme.colorScheme.primary,
                    width = 10f
                )
            }
        }
    }
}
