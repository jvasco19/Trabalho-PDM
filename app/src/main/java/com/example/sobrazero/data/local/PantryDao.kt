package com.example.sobrazero.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PantryDao {

    // produtos de uma conta
    @Query("SELECT * FROM pantry_item WHERE userId = :userId ORDER BY expiryDate ASC")
    fun getAll(userId: String): LiveData<List<PantryItem>>

    @Query("SELECT * FROM pantry_item WHERE userId = :userId ORDER BY expiryDate ASC")
    suspend fun getAllOnce(userId: String): List<PantryItem>

    @Query("SELECT * FROM pantry_item WHERE id = :id")
    suspend fun getById(id: Long): PantryItem?

    @Insert
    suspend fun insert(item: PantryItem): Long

    // se o id já existir substitui
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PantryItem>)

    @Update
    suspend fun update(item: PantryItem)

    @Delete
    suspend fun delete(item: PantryItem)
}
