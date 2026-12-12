package com.example.sobrazero.data.repository

import androidx.lifecycle.LiveData
import com.example.sobrazero.data.local.AppDatabase
import com.example.sobrazero.data.local.PantryItem
import android.content.Context
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class PantryRepository(context: Context) {
    private val dao = AppDatabase.getInstance(context).pantryDao()
    private val authRepository = AuthRepository()
    private val firestore = FirebaseFirestore.getInstance()

    private fun userId(): String {
        val user = authRepository.currentUser()
        if (user == null) {
            return ""
        }
        return user.id
    }

    private fun cloudPantry(): CollectionReference? {
        val id = userId()
        if (id.isEmpty())
            return null
        return firestore.collection("users").document(id).collection("pantry")
    }

    fun getAll(): LiveData<List<PantryItem>> {
        return dao.getAll(userId())
    }

    suspend fun getAllOnce(): List<PantryItem> {
        return dao.getAllOnce(userId())
    }

    suspend fun getById(id: Long): PantryItem? {
        return dao.getById(id)
    }

    suspend fun add(item: PantryItem): Long {
        val itemOfUser = item.copy(userId = userId())
        val id = dao.insert(itemOfUser)

        val cloud = cloudPantry()
        if (cloud != null) {
            cloud.document(id.toString()).set(itemOfUser.copy(id = id))
        }
        return id
    }

    suspend fun update(item: PantryItem){
        dao.update(item)

        val cloud = cloudPantry()
        if (cloud != null) {
            cloud.document(item.id.toString()).set(item)
        }
    }

    suspend fun delete(item: PantryItem){
        dao.delete(item)

        val cloud = cloudPantry()
        if (cloud != null) {
            cloud.document(item.id.toString()).delete()
        }
    }

    suspend fun syncWithCloud(){
        val cloud = cloudPantry()
        if (cloud == null)
            return

        val local = dao.getAllOnce(userId())
        if (local.isEmpty()) {
            try {
                val result = cloud.get().await()
                val items = result.toObjects(PantryItem::class.java)
                dao.insertAll(items)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // sem ligação
            }
        } else {
            for (item in local){
                cloud.document(item.id.toString()).set(item)
            }
        }
    }
}