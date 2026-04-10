package nl.hva.myplaces.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import nl.hva.myplaces.viewmodel.locations.LocationsViewModel
import nl.hva.myplaces.R
import nl.hva.myplaces.data.Location
import nl.hva.myplaces.data.toKmString
import nl.hva.myplaces.data.toLatLng
import nl.hva.myplaces.ui.components.AddLocationBottomSheet
import nl.hva.myplaces.ui.components.LocationDetailDialog
import nl.hva.myplaces.ui.components.StarRatingBar
import nl.hva.myplaces.viewmodel.locations.LocationTrackingViewModel


@Composable
fun HomeScreen(
    onSettingsClick: () -> Unit = {}
) {
    val context = LocalContext.current

    val locationsVM: LocationsViewModel = hiltViewModel()
    val locationTrackingVM: LocationTrackingViewModel = hiltViewModel()

    val googleLocations by locationsVM.googleLocations.collectAsState()
    val userLocation by locationTrackingVM.userLocation.collectAsState()


    val userId = locationsVM.currentUserId
    if (userId == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Please sign in")
        }
        return
    }

    val savedLocations by locationsVM.savedLocations.collectAsState()
    var selectedLocation by remember { mutableStateOf<Location?>(null) }


    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                locationTrackingVM.fetchLastKnownLocation()
            }
        }

    /**
     * Location adding functionality
     */

    var newLocationLatLng by remember { mutableStateOf<LatLng?>(null) }
    val sharedLocations by locationsVM.sharedLocations.collectAsState()



    LaunchedEffect(userId) {
        locationsVM.fetchLocations(userId)
    }


    LaunchedEffect(Unit) {
        locationsVM.initPlaces(context)

        val hasPermission =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            locationTrackingVM.fetchLastKnownLocation()
        } else {
            locationPermissionLauncher.launch(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

    }

    LaunchedEffect(userLocation) {
        userLocation?.let { latLng ->
            locationsVM.getNearbyPlaces(
                lat = latLng.latitude,
                lng = latLng.longitude,
                radiusMeters = 1000
            )
        }
    }


    LaunchedEffect(userLocation) {
        userLocation?.let {
            locationsVM.fetchSharedLocations(it, 1000.0)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (newLocationLatLng != null) {
            AddLocationBottomSheet(
                latLng = newLocationLatLng!!,
                onDismiss = { newLocationLatLng = null },
                onSave = { location ->
                    locationsVM.saveSharedLocation(location)
                    newLocationLatLng = null
                }
            )
        }

        GoogleMapScreen(
            googleLocations = googleLocations,
            userLocation = userLocation,
            sharedLocations = sharedLocations,
            savedLocations = savedLocations,
            newLocationLatLng = newLocationLatLng,
            onLocationClick = { location -> selectedLocation = location },

            onMapLongClick = { latLng ->
                newLocationLatLng = latLng
            }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }

        }

        selectedLocation?.let { location ->
            val isSaved = savedLocations.any { it.id == location.id }
            LocationDetailDialog(
                location = location,
                isSaved = isSaved,
                onDismiss = { selectedLocation = null },
                locationTrackingVM,
                onToggleSaved = {
                    if (isSaved) {
                        locationsVM.deleteLocation(userId, location.id)
                    } else {
                        locationsVM.saveLocation(location, userId)
                    }

                }
            )
        }

    }
}

@Composable
fun GoogleMapScreen(
    googleLocations: List<Location>,
    userLocation: LatLng?,
    sharedLocations: List<Location>,
    savedLocations: List<Location>,
    newLocationLatLng: LatLng?,
    onLocationClick: (Location) -> Unit,
    onMapLongClick: (LatLng) -> Unit

) {

    val cameraPositionState = rememberCameraPositionState()


    LaunchedEffect(userLocation) {
        userLocation?.let {
            cameraPositionState.position = CameraPosition.fromLatLngZoom(
                it,
                14F
            )
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = MapProperties(isMyLocationEnabled = true),
        uiSettings = MapUiSettings(myLocationButtonEnabled = true),
        onMapLongClick = onMapLongClick
    ) {

        val locations = googleLocations + sharedLocations + savedLocations

        locations.forEach { location ->
            location.toLatLng()?.let { latLng ->
                val (icon, zIndex) = when {
                    savedLocations.contains(location) -> BitmapDescriptorFactory.defaultMarker(
                        BitmapDescriptorFactory.HUE_GREEN
                    ) to 3f
                    sharedLocations.contains(location) -> BitmapDescriptorFactory.defaultMarker(
                        BitmapDescriptorFactory.HUE_AZURE
                    ) to 2f
                    else -> BitmapDescriptorFactory.defaultMarker(
                        BitmapDescriptorFactory.HUE_RED
                    ) to 1f

                }
                Marker(
                    state = MarkerState(latLng),
                    title = location.displayName,
                    snippet = location.description,
                    icon = icon,
                    onClick = {
                        onLocationClick(location)
                        true
                    },
                    zIndex = zIndex
                )
            }
        }
        newLocationLatLng?.let { latLng ->
            Marker(
                state = MarkerState(latLng),
                title = "New location",
                icon = BitmapDescriptorFactory.defaultMarker(
                    BitmapDescriptorFactory.HUE_CYAN
                ),
                zIndex = 3f
            )
        }

    }
}
