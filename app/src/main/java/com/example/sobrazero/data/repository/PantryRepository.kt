package com.example.sobrazero.data.repository

import androidx.lifecycle.LiveData
import com.example.sobrazero.data.local.AppDatabase
import com.example.sobrazero.data.local.PantryItem
import android.content.Context

class PantryRepository(context: Context) {
    private val dao = AppDatabase.getInstance(context).pantryDao()
    private val authRepository = AuthRepository()

    private fun userId(): String {
        val user = authRepository.currentUser()
        if (user == null) {
            return ""
        }
        return user.id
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
        return dao.insert(itemOfUser)
    }

    suspend fun update(item: PantryItem){
        dao.update(item)
    }

    suspend fun delete(item: PantryItem){
        dao.delete(item)
    }
}