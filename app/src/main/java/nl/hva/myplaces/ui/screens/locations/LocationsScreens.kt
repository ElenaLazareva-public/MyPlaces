package nl.hva.myplaces.ui.screens.locations

import androidx.annotation.StringRes
import nl.hva.myplaces.R

sealed class LocationsScreens (
    val route: String,
            @StringRes val labelResourceId: Int )
{
    object SavedLocations : LocationsScreens(route = "savedlocations", R.string.saved_locations)
    object LocationDetails : LocationsScreens(route = "location/{locationId}", R.string.location_details) {
        fun createRoute(locationId: String) =
            "location/$locationId"
    }

}