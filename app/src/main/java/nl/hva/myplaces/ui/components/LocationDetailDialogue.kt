package nl.hva.myplaces.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import nl.hva.myplaces.R
import nl.hva.myplaces.data.Location
import nl.hva.myplaces.data.toKmString
import nl.hva.myplaces.data.toLatLng
import nl.hva.myplaces.ui.screens.locations.LocationMapPreview
import nl.hva.myplaces.viewmodel.locations.LocationTrackingViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDetailDialog(
    location: Location,
    isSaved: Boolean,
    onDismiss: () -> Unit,
    locationTrackingVM: LocationTrackingViewModel,
    onToggleSaved: () -> Unit,
) {
    val userLocation by locationTrackingVM.userLocation.collectAsState()
    val distanceMeters = location.toLatLng()?.let { target ->
        userLocation?.let { locationTrackingVM.distanceTo(it, target) }
    }

    var showRoute by remember { mutableStateOf(false) }

    val destination = location.toLatLng()




    AlertDialog(
        title = {
            Text(
                location.displayName,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.headlineMedium
            )
        },
        text = {
            Column {
                location.photoUri?.let {
                    AsyncImage(
                        model = it,
                        contentDescription = location.displayName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)

                    )
                }
                Spacer(Modifier.padding(4.dp))

                distanceMeters?.let { distance ->
                    Text(distance.toKmString())
                }

                Text(text = location.description)
                Spacer(Modifier.padding(4.dp))


                StarRatingBar(5, location.rating, {})

                OutlinedButton(
                    onClick = { showRoute = !showRoute },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Directions,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (showRoute) "Hide route" else "See route")
                }

                if (showRoute && destination != null) {
                    Spacer(Modifier.height(12.dp))

                    LocationMapPreview(
                        destination = destination,
                        userLocation = userLocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    )
                }
            }

        },
        onDismissRequest = onDismiss,

        confirmButton = {
            IconButton(
                onClick = onToggleSaved)
            {
                Icon(
                    painterResource(
                        if (isSaved)
                            R.drawable.baseline_favorite_24
                        else
                            R.drawable.outlined_heart_plus
                    ),
                    contentDescription = if (isSaved) "Saved" else "Save"
                )

            }
        },
        dismissButton = {
            TextButton(
                onClick = { onDismiss() }
            ) {
                Text("Close")
            }

        },
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp)),
        containerColor = MaterialTheme.colorScheme.background,

        )
}
