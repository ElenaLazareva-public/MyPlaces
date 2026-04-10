package nl.hva.myplaces.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import nl.hva.myplaces.data.Location
import javax.inject.Inject
import com.google.android.gms.maps.model.LatLng


class SharedLocationsRepository @Inject constructor(
    private val firestore: FirebaseFirestore
){
    private val sharedCollection =
        firestore.collection("shared_locations")


    suspend fun saveSharedLocation(location: Location): String {
        sharedCollection
            .document(location.id)
            .set(location)
            .await()
        return location.id
    }

    suspend fun getSharedLocationsInRadius(
        center: LatLng,
        radiusMeters: Double
    ): List<Location> {
        val copyCollection = sharedCollection
            .get()
            .await()

        return copyCollection.toObjects(Location::class.java)
    }

}