package com.grit.app.di

import android.content.Context
import com.grit.app.data.local.GritDatabase
import com.grit.app.data.local.dao.*
import com.grit.app.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): GritDatabase =
        GritDatabase.getInstance(ctx)

    @Provides @Singleton
    fun provideHabitGroupDao(db: GritDatabase): HabitGroupDao = db.habitGroupDao()

    @Provides @Singleton
    fun provideHabitDao(db: GritDatabase): HabitDao = db.habitDao()

    @Provides @Singleton
    fun provideHabitEntryDao(db: GritDatabase): HabitEntryDao = db.habitEntryDao()

    @Provides @Singleton
    fun provideHabitRepository(impl: HabitRepositoryImpl): HabitRepository = impl
}
