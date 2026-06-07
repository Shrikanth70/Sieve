package com.sieve.declutter.core.di

import android.content.Context
import androidx.room.Room
import com.sieve.declutter.core.database.AppDatabase
import com.sieve.declutter.core.database.UserDao
import com.sieve.declutter.core.database.SieveEntryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "sieve_database"
        ).build()
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun provideSieveEntryDao(database: AppDatabase): SieveEntryDao {
        return database.sieveEntryDao()
    }
}
