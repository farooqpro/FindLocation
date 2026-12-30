package com.example.familylocate.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Talks to a single Firestore collection: "locations".
 * Document id == the signed-in user's uid.
 * Everyone in the family app shares the same Firebase project, so everyone
 * reads the same collection. Each person can only write their own document
 * if you set the Firestore security rules shown in the project README.
 */
class LocationRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    val myUid: String?
        get() = auth.currentUser?.uid

    /** Live stream of everyone who is currently sharing. */
    fun observeFamily(): Flow<List<FamilyMember>> = callbackFlow {
        val registration = db.collection("locations")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val members = snapshot.documents.mapNotNull { doc ->
                    val lat = doc.getDouble("lat") ?: return@mapNotNull null
                    val lng = doc.getDouble("lng") ?: return@mapNotNull null
                    FamilyMember(
                        id = doc.id,
                        name = doc.getString("name") ?: "Someone",
                        lat = lat,
                        lng = lng,
                        updatedAt = doc.getLong("updatedAt") ?: 0L
                    )
                }
                trySend(members)
            }
        awaitClose { registration.remove() }
    }

    /** Publish (or update) my own current location. */
    fun shareLocation(name: String, lat: Double, lng: Double) {
        val uid = myUid ?: return
        val data = mapOf(
            "name" to name,
            "lat" to lat,
            "lng" to lng,
            "updatedAt" to System.currentTimeMillis()
        )
        db.collection("locations").document(uid).set(data)
    }

    /** Stop sharing: remove my document so others no longer see me. */
    fun stopSharing() {
        val uid = myUid ?: return
        db.collection("locations").document(uid).delete()
    }
}
