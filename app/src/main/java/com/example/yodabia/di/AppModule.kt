package com.example.yodabia.di

import android.content.Context
import androidx.room.Room
import com.example.yodabia.data.local.MeasurementDao
import com.example.yodabia.data.local.YodaBiaDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): YodaBiaDatabase {
        return Room.databaseBuilder(
            context,
            YodaBiaDatabase::class.java,
            "yoda_bia.db"
        ).build()
    }

    @Provides
    fun provideMeasurementDao(database: YodaBiaDatabase): MeasurementDao {
        return database.measurementDao()
    }
}
