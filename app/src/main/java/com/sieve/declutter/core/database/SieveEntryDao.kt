package com.sieve.declutter.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SieveEntryDao {
    @Query("SELECT * FROM sieve_entries ORDER BY timestamp DESC")
    fun getAllEntriesFlow(): Flow<List<SieveEntryEntity>>

    @Query("SELECT * FROM sieve_entries ORDER BY timestamp DESC")
    suspend fun getAllEntries(): List<SieveEntryEntity>

    @Query("SELECT * FROM sieve_entries WHERE id = :id LIMIT 1")
    suspend fun getEntryById(id: Long): SieveEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: SieveEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: SieveEntryEntity)

    @Delete
    suspend fun deleteEntry(entry: SieveEntryEntity)
}
