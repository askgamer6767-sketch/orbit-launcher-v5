package dev.orbit.launcher.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.orbit.launcher.core.datastore.OrbitPreferencesRepository
import dev.orbit.launcher.core.domain.AppRepository
import dev.orbit.launcher.core.domain.BackupRepository
import dev.orbit.launcher.core.domain.GestureActionRepository
import dev.orbit.launcher.core.domain.PluginRegistry
import dev.orbit.launcher.core.domain.PredictionEngine
import dev.orbit.launcher.core.domain.PrivacyRepository
import dev.orbit.launcher.core.domain.ProductivityRepository
import dev.orbit.launcher.core.domain.SearchRepository
import dev.orbit.launcher.core.domain.ThemeRepository
import dev.orbit.launcher.core.launcher.AndroidAppRepository
import dev.orbit.launcher.core.launcher.AndroidPrivacyRepository
import dev.orbit.launcher.core.launcher.AndroidSearchRepository
import dev.orbit.launcher.core.launcher.DeclarativePluginRegistry
import dev.orbit.launcher.core.launcher.HeuristicPredictionEngine
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAppRepository(impl: AndroidAppRepository): AppRepository

    @Binds
    @Singleton
    abstract fun bindSearchRepository(impl: AndroidSearchRepository): SearchRepository

    @Binds
    @Singleton
    abstract fun bindPredictionEngine(impl: HeuristicPredictionEngine): PredictionEngine

    @Binds
    @Singleton
    abstract fun bindThemeRepository(impl: OrbitPreferencesRepository): ThemeRepository

    @Binds
    @Singleton
    abstract fun bindGestureRepository(impl: OrbitPreferencesRepository): GestureActionRepository

    @Binds
    @Singleton
    abstract fun bindProductivityRepository(impl: OrbitPreferencesRepository): ProductivityRepository

    @Binds
    @Singleton
    abstract fun bindBackupRepository(impl: OrbitPreferencesRepository): BackupRepository

    @Binds
    @Singleton
    abstract fun bindPrivacyRepository(impl: AndroidPrivacyRepository): PrivacyRepository

    @Binds
    @Singleton
    abstract fun bindPluginRegistry(impl: DeclarativePluginRegistry): PluginRegistry
}
