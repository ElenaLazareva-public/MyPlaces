package nl.hva.myplaces.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import jakarta.inject.Inject
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import nl.hva.myplaces.data.Location

class SavedLocationsRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    val gson = Gson()

    suspend fun getLocationsFromFirestore(userId: String): List<Location> {
        return try {
            val result = withTimeout(5_000) {
                firestore.collection("users")
                    .document(userId)
                    .collection("savedLocations")
                    .get()
                    .await()
            }
            result.documents.mapNotNull { document ->
                gson.fromJson(gson.toJson(document.data), Location::class.java)
            }
        } catch (e: Exception) {
            emptyList()
        }

    }

    suspend fun saveLocationToFirestore(location: Location?, userId: String): String? {
        if (location == null) {
            Log.e("FirestoreDebug", "Location is null")
            return "No data to save"
        }


        Log.d("FirestoreDebug", "=== Starting save operation ===")
        Log.d("FirestoreDebug", "User ID: $userId")
        Log.d("FirestoreDebug", "Location: $location")

        // Add a new document with a generated id.
        return try {
            val docRef = firestore.collection("users")
                .document(userId)
                .collection("savedLocations")
                .document(location.id)
            Log.d("FirestoreDebug", "Document path: ${docRef.path}")
            withTimeout(5000) {
                docRef.set(location).await()
            }
            null
        } catch (e: Exception) {
            e.message ?: "Firestore error"
        }
    }

    suspend fun deleteLocationFromFirestore(userId: String, locationId: String) {

        firestore.collection("users")
            .document(userId)
            .collection("savedLocations")
            .document(locationId)
            .delete()
            .await()

    }


}