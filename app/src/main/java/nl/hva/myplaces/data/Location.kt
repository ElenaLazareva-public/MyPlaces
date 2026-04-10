package nl.hva.myplaces.data

import kotlinx.serialization.Serializable

@Serializable
data class Location (
    val id: String = "",
    val displayName: String = "",
    val coordinates: String = "",
    val description: String = "",
    val rating: Double = 0.0,
    val photoUri: String? = null
    )

data class LocationWithDistance(
    val location: Location,
    val distanceMeters: Float? = null
)