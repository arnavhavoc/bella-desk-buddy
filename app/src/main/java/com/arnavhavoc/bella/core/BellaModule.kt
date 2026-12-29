package com.arnavhavoc.bella.core

import android.content.Context
import androidx.room.Room
import com.arnavhavoc.bella.brain.AiProviderTester
import com.arnavhavoc.bella.brain.OkHttpProviderTester
import com.arnavhavoc.bella.data.ActionLogDao
import com.arnavhavoc.bella.data.BellaDatabase
import com.arnavhavoc.bella.data.BellaPreferences
import com.arnavhavoc.bella.data.MemoryNoteDao
import com.arnavhavoc.bella.data.ReminderDao
import com.arnavhavoc.bella.data.SettingsStore
import com.arnavhavoc.bella.service.ThermalMonitor
import com.arnavhavoc.bella.service.ThermalSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import okhttp3.OkHttpClient

@Module
@InstallIn(SingletonComponent::class)
object BellaModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BellaDatabase =
        Room.databaseBuilder(context, BellaDatabase::class.java, "bella.db")
            .fallbackToDestructiveMigration(dropAllTables = false)
            .build()

    @Provides
    fun provideActionLogDao(db: BellaDatabase): ActionLogDao = db.actionLogDao()

    @Provides
    fun provideMemoryNoteDao(db: BellaDatabase): MemoryNoteDao = db.memoryNoteDao()

    @Provides
    fun provideReminderDao(db: BellaDatabase): ReminderDao = db.reminderDao()

    @Provides
    @Singleton
    fun provideLatencyRecorder(): LatencyRecorder = InMemoryLatencyTracker()

    @Provides
    @Singleton
    fun provideAiProviderTester(
        client: OkHttpClient,
        latencyRecorder: LatencyRecorder
    ): AiProviderTester = OkHttpProviderTester(client, latencyRecorder)

    @Provides
    @Singleton
    fun provideSettingsStore(impl: BellaPreferences): SettingsStore = impl

    @Provides
    @Singleton
    fun provideThermalSource(impl: ThermalMonitor): ThermalSource = impl
}
