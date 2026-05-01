package com.example.kotlinlab5.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.kotlinlab5.data.local.dao.AirportDao
import com.example.kotlinlab5.data.local.dao.FavoriteDao
import com.example.kotlinlab5.data.local.entity.AirportEntity
import com.example.kotlinlab5.data.local.entity.FavoriteEntity

@Database(
    entities = [
        AirportEntity::class,
        FavoriteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun airportDao(): AirportDao

    abstract fun favoriteDao(): FavoriteDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flight_search_database"
                )
                    .createFromAsset("flight_search.db")
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}