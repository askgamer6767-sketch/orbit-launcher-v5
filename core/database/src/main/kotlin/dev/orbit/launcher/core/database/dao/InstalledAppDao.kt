package dev.orbit.launcher.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import dev.orbit.launcher.core.database.entity.InstalledAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InstalledAppDao {
    @Query("SELECT * FROM installed_apps WHERE isHidden = 0 ORDER BY label COLLATE NOCASE ASC")
    fun observeVisibleApps(): Flow<List<InstalledAppEntity>>

    @Query("SELECT * FROM installed_apps ORDER BY label COLLATE NOCASE ASC")
    fun observeAllApps(): Flow<List<InstalledAppEntity>>

    @Upsert
    suspend fun upsertAll(apps: List<InstalledAppEntity>)

    @Query("UPDATE installed_apps SET launchCount = launchCount + 1, lastLaunchEpochMillis = :now WHERE stableId = :stableId")
    suspend fun markLaunched(stableId: String, now: Long)

    @Query("UPDATE installed_apps SET isHidden = :hidden WHERE stableId = :stableId")
    suspend fun setHidden(stableId: String, hidden: Boolean)

    @Query("DELETE FROM installed_apps WHERE stableId NOT IN (:stableIds)")
    suspend fun deleteMissing(stableIds: List<String>)
}
