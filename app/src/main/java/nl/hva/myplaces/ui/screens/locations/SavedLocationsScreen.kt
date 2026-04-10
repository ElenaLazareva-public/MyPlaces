package nl.hva.myplaces.ui.screens.locations

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import nl.hva.myplaces.ui.components.LocationCard
import nl.hva.myplaces.data.Location
import nl.hva.myplaces.ui.components.LocationSearchBar
import nl.hva.myplaces.viewmodel.locations.LocationsViewModel
import coil.compose.AsyncImage
import nl.hva.myplaces.data.LocationWithDistance
import nl.hva.myplaces.data.toLatLng
import nl.hva.myplaces.ui.components.StarRatingBar
import nl.hva.myplaces.viewmodel.locations.LocationTrackingViewModel
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedLocationsScreen(navController: NavController) {

    val userId = FirebaseAuth.getInstance().currentUser?.uid
    if (userId == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Please sign in")
        }
        return
    }
    /**
     * ViewModels used
     */
    val locationsVM: LocationsViewModel = hiltViewModel()
    val locationTrackingVM: LocationTrackingViewModel = hiltViewModel()

    val userLocation by locationTrackingVM.userLocation.collectAsState()
    val locations by locationsVM.savedLocations.collectAsState()


    val searchQuery = remember { TextFieldState() }
    val query = searchQuery.text.toString().trim().lowercase()

    var expanded by rememberSaveable { mutableStateOf(false) }


    val locationsWithDistance = remember(locations, userLocation) {
        if (userLocation == null)
            return@remember emptyList()

        locations.map { loc ->
            val target = loc.toLatLng()
            val distance = target?.let {
                locationTrackingVM.distanceTo(userLocation!!, it)
            }
            LocationWithDistance(loc, distance)
        }
    }

    val filteredLocations = remember(locationsWithDistance, query) {
        val filtered = if (query.isBlank()) {
            locationsWithDistance
        } else {
            locationsWithDistance.filter {
                it.location.displayName.lowercase().contains(query) ||
                        it.location.description.lowercase().contains(query)
            }
        }

        filtered.sortedBy { it.distanceMeters ?: Float.MAX_VALUE }
    }

    LaunchedEffect(true) {
        locationsVM.fetchLocations(userId)
    }
    LaunchedEffect(true) {
        locationTrackingVM.fetchLastKnownLocation()
    }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)


    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(24.dp)
                )
            }
            LocationSearchBar(
                searchQuery,
                expanded = expanded,
                modifier = Modifier,
                onExpandedChange = { expanded = it }
            )
        }

        Spacer(modifier = Modifier.width(8.dp))


        LazyColumn(
            modifier = Modifier
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(filteredLocations) { item ->
                SavedLocationCard(
                    location = item.location,
                    distanceMeters = item.distanceMeters,
                    onClick = {
                        navController.navigate(
                            LocationsScreens.LocationDetails.createRoute(item.location.id)
                        )
                    },
                    onDelete = {
                        locationsVM.deleteLocation(userId, item.location.id)
                    })
            }
        }
    }
}

@Composable
fun SavedLocationCard(
    location: Location,
    distanceMeters: Float?,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    LocationCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },

        ) {
        Row(
            modifier = Modifier.padding(8.dp)
        ) {
            location.photoUri?.let { uriString ->
                AsyncImage(
                    model = uriString,
                    contentDescription = location.displayName,
                    modifier = Modifier
                        .width(120.dp)
                    //  .padding(8.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))

            Column(
                modifier = Modifier
                    .weight(1F)
            ) {


                Text(
                    text = location.displayName,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = distanceMeters?.let {
                        String.format(
                            Locale.getDefault(),
                            "%.1f km away",
                            it / 1000.0
                        )
                    } ?: "Distance unavailable"
                )
                Spacer(modifier = Modifier.width(4.dp))

                StarRatingBar(5, location.rating, {})
                Text(text = location.rating.toString())
                Text(text = location.description)
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(40.dp)
            )
            {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    modifier = Modifier
                        .size(32.dp)
                )
            }
        }
    }
}


