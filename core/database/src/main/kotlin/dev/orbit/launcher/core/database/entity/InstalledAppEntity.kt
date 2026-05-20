package dev.orbit.launcher.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.orbit.launcher.core.model.AppCategory
import dev.orbit.launcher.core.model.InstalledApp

@Entity(tableName = "installed_apps")
data class InstalledAppEntity(
    @PrimaryKey val stableId: String,
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: String,
    val installEpochMillis: Long,
    val lastLaunchEpochMillis: Long?,
    val launchCount: Int,
    val isHidden: Boolean,
)

fun InstalledAppEntity.toModel(): InstalledApp = InstalledApp(
    packageName = packageName,
    activityName = activityName,
    label = label,
    category = runCatching { AppCategory.valueOf(category) }.getOrDefault(AppCategory.OTHER),
    installEpochMillis = installEpochMillis,
    lastLaunchEpochMillis = lastLaunchEpochMillis,
    launchCount = launchCount,
    isHidden = isHidden,
)

fun InstalledApp.toEntity(): InstalledAppEntity = InstalledAppEntity(
    stableId = stableId,
    packageName = packageName,
    activityName = activityName,
    label = label,
    category = category.name,
    installEpochMillis = installEpochMillis,
    lastLaunchEpochMillis = lastLaunchEpochMillis,
    launchCount = launchCount,
    isHidden = isHidden,
)
