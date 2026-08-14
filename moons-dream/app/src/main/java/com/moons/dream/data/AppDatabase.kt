package com.moons.dream.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.moons.dream.data.dao.DreamDao
import com.moons.dream.data.entity.DreamEntity
import com.moons.dream.data.entity.DreamFts

@Database(
    entities = [DreamEntity::class, DreamFts::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dreamDao(): DreamDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "moons_dream.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
