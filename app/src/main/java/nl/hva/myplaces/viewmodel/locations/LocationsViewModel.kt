package nl.hva.myplaces.viewmodel.locations

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.CircularBounds
import com.google.android.libraries.places.api.model.PhotoMetadata
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchResolvedPhotoUriRequest
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.libraries.places.api.net.SearchNearbyRequest
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nl.hva.myplaces.data.Location
import nl.hva.myplaces.repository.AuthRepositoryImpl
import nl.hva.myplaces.repository.SavedLocationsRepository
import nl.hva.myplaces.repository.SharedLocationsRepository
import javax.inject.Inject

/**
 * Establishing the current user for the purposes of using the Firestore
 * Fetching places from Google Places API
 * Serializing Places into Locations
 * Saving/deleting/fetching locations to/from Firestore
 */
@HiltViewModel
class LocationsViewModel @Inject constructor(
    private val savedLocationsRepo: SavedLocationsRepository,
    private val authRepository: AuthRepositoryImpl,
    private val sharedLocationsRepo: SharedLocationsRepository,

    ) : ViewModel() {

    /**
     * Auth functionality
     */
    val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    val currentUser: FirebaseUser?
        get() = authRepository.getCurrentUser()

    /**
     * Functionality for fetching places from Google Places API
     */
    private lateinit var placesClient: PlacesClient

    private val _googleLocations = MutableStateFlow<List<Location>>(emptyList())
    val googleLocations: StateFlow<List<Location>> = _googleLocations
    val requiredFields = listOf(
        Place.Field.ID,
        Place.Field.DISPLAY_NAME,
        Place.Field.LOCATION,
        Place.Field.PHOTO_METADATAS,
        Place.Field.RATING,
//        Place.Field.TYPES,
        Place.Field.EDITORIAL_SUMMARY
    )

    fun initPlaces(context: Context) {
        if (!::placesClient.isInitialized) {
            placesClient = Places.createClient(context)
        }
    }

    fun getNearbyPlaces(
        lat: Double,
        lng: Double,
        radiusMeters: Int = 1000,
        //onResult: (List<Place>) -> Unit,
        //onError: (Exception) -> Unit
    ) {
        val center: LatLng = LatLng(lat, lng)
        val radius: CircularBounds = CircularBounds.newInstance(center, radiusMeters.toDouble())
        val request = SearchNearbyRequest.builder(radius, requiredFields)
            .build()

        placesClient.searchNearby(request)
            .addOnSuccessListener { response ->
                _googleLocations.value = response.places.map { place ->
                    placeToLocation(place, null)
                }

                response.places.forEach { place ->
                    place.photoMetadatas?.firstOrNull()?.let { metadata ->
                        fetchPhotoUri(metadata) { uri ->
                            uri ?: return@fetchPhotoUri

                            _googleLocations.update { current ->
                                current.map {
                                    if (it.id == place.id) {
                                        it.copy(photoUri = uri.toString())
                                    } else it
                                }

                            }
                        }
                    }
                }
            }

    }

    fun fetchPhotoUri(photoMetadata: PhotoMetadata, onResult: (Uri?) -> Unit) {
        val request = FetchResolvedPhotoUriRequest.builder(photoMetadata).build()
        placesClient.fetchResolvedPhotoUri(request)
            .addOnSuccessListener { response -> onResult(response.uri) }
            .addOnFailureListener { onResult(null) }
    }

    /**
     * Locations functionality - serializing a place into a Location object
     * saving Location to Firestore
     * fetching locations from Firestore
     */

    private val _locations = MutableStateFlow<List<Location>>(emptyList())
    val savedLocations: StateFlow<List<Location>> = _locations

    private val _saveSuccess = MutableLiveData<String?>()
    val saveSuccess: LiveData<String?>
        get() = _saveSuccess

    fun placeToLocation(place: Place, imageUri: String?): Location {
        val lat = place.location?.latitude
        val lng = place.location?.longitude

        return Location(
            id = place.id ?: error("Place ID missing"),
            displayName = place.displayName ?: "Unknown",
            coordinates = "$lat,$lng",
            description = place.editorialSummary ?: "",
            rating = place.rating ?: 0.0,
            photoUri = imageUri
        )
    }

    fun saveLocation(location: Location, userId: String) {
        viewModelScope.launch {
            val result =
                savedLocationsRepo.saveLocationToFirestore(location, userId)
            _locations.value = _locations.value + location
            _saveSuccess.value = result
        }
    }

    fun fetchLocations(userId: String) {
        viewModelScope.launch {
            val result = savedLocationsRepo.getLocationsFromFirestore(userId)
            _locations.value = result
        }
    }

    fun deleteLocation(userId: String, locationId: String) {
        viewModelScope.launch {
            savedLocationsRepo.deleteLocationFromFirestore(userId, locationId)
            fetchLocations(userId)
        }
    }

    /**
     * Shared locations functionality allowing a user to add locations
     * available to all users
     */

    private val _sharedLocations = MutableStateFlow<List<Location>>(emptyList())
    val sharedLocations: StateFlow<List<Location>> = _sharedLocations

    fun saveSharedLocation(location: Location) {
        viewModelScope.launch {
            try {
                Log.d("SharedLocation", "Saving: $location")
                sharedLocationsRepo.saveSharedLocation(location)
                Log.d("SharedLocation", "Saved successfully")
                _sharedLocations.value = _sharedLocations.value + location
                Log.d("Displaying new location", "Location displayed: ${location}")
            } catch (e: Exception) {
                Log.e("SharedLocation", "Save failed", e)
            }
        }
    }

    fun fetchSharedLocations(center: LatLng, radiusMeters: Double) {
        viewModelScope.launch {
            val result = sharedLocationsRepo.getSharedLocationsInRadius(center, radiusMeters)
            _sharedLocations.value = result
        }
    }


}