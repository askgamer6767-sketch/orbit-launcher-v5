package dev.orbit.launcher.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import dev.orbit.launcher.core.database.entity.FocusProfileEntity
import dev.orbit.launcher.core.database.entity.GestureBindingEntity
import dev.orbit.launcher.core.database.entity.ThemePresetEntity
import dev.orbit.launcher.core.database.entity.UsageEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: UsageEventEntity)

    @Query("SELECT * FROM usage_events ORDER BY occurredAtEpochMillis DESC LIMIT :limit")
    fun observeRecent(limit: Int = 100): Flow<List<UsageEventEntity>>
}

@Dao
interface ThemePresetDao {
    @Query("SELECT * FROM theme_presets ORDER BY name COLLATE NOCASE ASC")
    fun observeThemes(): Flow<List<ThemePresetEntity>>

    @Upsert
    suspend fun upsert(theme: ThemePresetEntity)
}

@Dao
interface GestureBindingDao {
    @Query("SELECT * FROM gesture_bindings ORDER BY gesture ASC")
    fun observeBindings(): Flow<List<GestureBindingEntity>>

    @Upsert
    suspend fun upsert(binding: GestureBindingEntity)
}

@Dao
interface FocusProfileDao {
    @Query("SELECT * FROM focus_profiles ORDER BY name COLLATE NOCASE ASC")
    fun observeProfiles(): Flow<List<FocusProfileEntity>>

    @Upsert
    suspend fun upsert(profile: FocusProfileEntity)
}
