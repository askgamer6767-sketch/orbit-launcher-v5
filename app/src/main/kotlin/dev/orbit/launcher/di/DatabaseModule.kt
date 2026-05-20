package dev.orbit.launcher.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.orbit.launcher.core.database.OrbitDatabase
import dev.orbit.launcher.core.datastore.orbitDataStore
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideOrbitDatabase(
        @ApplicationContext context: Context,
    ): OrbitDatabase = Room.databaseBuilder(
        context,
        OrbitDatabase::class.java,
        "orbit-launcher.db",
    ).build()

    @Provides
    @Singleton
    fun provideOrbitDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.orbitDataStore
}
