package com.example.yodabia.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [MeasurementEntity::class],
    version = 1,
    exportSchema = false
)
abstract class YodaBiaDatabase : RoomDatabase() {
    abstract fun measurementDao(): MeasurementDao
}
