package com.dicelock.di

import android.content.Context
import androidx.room.Room
import com.dicelock.data.local.db.DiceLockDatabase
import com.dicelock.data.repository.AchievementRepositoryImpl
import com.dicelock.data.repository.AppRepositoryImpl
import com.dicelock.data.repository.DashboardRepositoryImpl
import com.dicelock.data.repository.DiceRepositoryImpl
import com.dicelock.data.repository.SessionRepositoryImpl
import com.dicelock.data.repository.SettingsRepositoryImpl
import com.dicelock.data.repository.StatisticsRepositoryImpl
import com.dicelock.domain.repository.AchievementRepository
import com.dicelock.domain.repository.AppRepository
import com.dicelock.domain.repository.DashboardRepository
import com.dicelock.domain.repository.DiceRepository
import com.dicelock.domain.repository.SessionRepository
import com.dicelock.domain.repository.SettingsRepository
import com.dicelock.domain.repository.StatisticsRepository
import com.dicelock.util.SecureDiceRoller
import dagger.Binds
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
    fun provideDatabase(@ApplicationContext context: Context): DiceLockDatabase =
        Room.databaseBuilder(context, DiceLockDatabase::class.java, "dicelock.db").build()

    @Provides fun provideControlledAppDao(db: DiceLockDatabase): com.dicelock.data.local.dao.ControlledAppDao =
        db.controlledAppDao()

    @Provides fun provideUnlockHistoryDao(db: DiceLockDatabase): com.dicelock.data.local.dao.UnlockHistoryDao =
        db.unlockHistoryDao()

    @Provides fun provideDailyUsageDao(db: DiceLockDatabase): com.dicelock.data.local.dao.DailyUsageDao =
        db.dailyUsageDao()

    @Provides fun provideAchievementDao(db: DiceLockDatabase): com.dicelock.data.local.dao.AchievementDao =
        db.achievementDao()

    @Provides fun provideLifetimeStatsDao(db: DiceLockDatabase): com.dicelock.data.local.dao.LifetimeStatsDao =
        db.lifetimeStatsDao()

    @Provides fun provideAppSkipStatsDao(db: DiceLockDatabase): com.dicelock.data.local.dao.AppSkipStatsDao =
        db.appSkipStatsDao()
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideSecureDiceRoller(): SecureDiceRoller = SecureDiceRoller()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAppRepository(impl: AppRepositoryImpl): AppRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindDiceRepository(impl: DiceRepositoryImpl): DiceRepository

    @Binds
    @Singleton
    abstract fun bindDashboardRepository(impl: DashboardRepositoryImpl): DashboardRepository

    @Binds
    @Singleton
    abstract fun bindStatisticsRepository(impl: StatisticsRepositoryImpl): StatisticsRepository

    @Binds
    @Singleton
    abstract fun bindAchievementRepository(impl: AchievementRepositoryImpl): AchievementRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository
}
