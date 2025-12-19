package ru.netology.yandexmaps.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ru.netology.yandexmaps.dao.LocationDao
import ru.netology.yandexmaps.entity.LocationEntity

@Database(entities = [LocationEntity::class], version = 1)
abstract class LocationDB : RoomDatabase() {
    abstract val locationDao: LocationDao

    companion object {
        @Volatile
        private var instance: LocationDB? = null

        fun getInstance(context: Context): LocationDB {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context) =
            Room.databaseBuilder(context, LocationDB::class.java, "Location.db")
                .fallbackToDestructiveMigration(true)
                .build()
    }
}