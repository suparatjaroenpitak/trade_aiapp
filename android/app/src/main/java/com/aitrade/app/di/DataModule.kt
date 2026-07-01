package com.aitrade.app.di

import android.content.Context
import com.aitrade.app.data.local.datastore.TokenDataStore
import com.aitrade.app.data.repository.AiRepositoryImpl
import com.aitrade.app.data.repository.TradeRepositoryImpl
import com.aitrade.app.data.repository.AuthRepositoryImpl
import com.aitrade.app.data.repository.MarketRepositoryImpl
import com.aitrade.app.domain.repository.AiRepository
import com.aitrade.app.domain.repository.TradeRepository
import com.aitrade.app.domain.repository.AuthRepository
import com.aitrade.app.domain.repository.MarketRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideTokenDataStore(
        @ApplicationContext context: Context,
    ): TokenDataStore = TokenDataStore(context)

    @Provides
    @Singleton
    fun provideAuthRepository(
        impl: AuthRepositoryImpl,
    ): AuthRepository = impl

    @Provides
    @Singleton
    fun provideMarketRepository(
        impl: MarketRepositoryImpl,
    ): MarketRepository = impl

    @Provides
    @Singleton
    fun provideAiRepository(
        impl: AiRepositoryImpl,
    ): AiRepository = impl

    @Provides
    @Singleton
    fun provideTradeRepository(
        impl: TradeRepositoryImpl,
    ): TradeRepository = impl
}
