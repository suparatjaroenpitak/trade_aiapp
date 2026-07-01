package com.aitrade.app.di

import android.content.Context
import androidx.room.Room
import com.aitrade.app.data.local.db.AppDatabase
import com.aitrade.app.data.local.db.dao.CandleDao
import com.aitrade.app.data.local.db.dao.CoinDao
import com.aitrade.app.data.local.db.dao.NewsDao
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
            "aitrade_cache.db",
        ).fallbackToDestructiveMigration().build()
    }

    @Provides fun provideCoinDao(db: AppDatabase): CoinDao = db.coinDao()
    @Provides fun provideCandleDao(db: AppDatabase): CandleDao = db.candleDao()
    @Provides fun provideNewsDao(db: AppDatabase): NewsDao = db.newsDao()
}
