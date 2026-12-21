package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [HealthTipEntity::class, DailyLogEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class VitalLeafDatabase : RoomDatabase() {
    abstract fun healthTipDao(): HealthTipDao

    companion object {
        @Volatile
        private var instance: VitalLeafDatabase? = null

        fun getInstance(context: Context): VitalLeafDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    VitalLeafDatabase::class.java,
                    "vital_leaf.db",
                ).build().also { instance = it }
            }
        }
    }
}
