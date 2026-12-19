package com.panendurian.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [Pohon::class, Panen::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pohonDao(): PohonDao
    abstract fun panenDao(): PanenDao

    companion object {
        fun buat(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "panen_durian.db").build()
    }
}
