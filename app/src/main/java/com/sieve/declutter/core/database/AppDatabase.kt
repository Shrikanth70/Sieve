package com.sieve.declutter.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [UserEntity::class, SieveEntryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun sieveEntryDao(): SieveEntryDao
}
