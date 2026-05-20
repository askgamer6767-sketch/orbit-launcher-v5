package dev.orbit.launcher.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.orbit.launcher.core.database.dao.FocusProfileDao
import dev.orbit.launcher.core.database.dao.GestureBindingDao
import dev.orbit.launcher.core.database.dao.InstalledAppDao
import dev.orbit.launcher.core.database.dao.ThemePresetDao
import dev.orbit.launcher.core.database.dao.UsageEventDao
import dev.orbit.launcher.core.database.entity.FocusProfileEntity
import dev.orbit.launcher.core.database.entity.GestureBindingEntity
import dev.orbit.launcher.core.database.entity.InstalledAppEntity
import dev.orbit.launcher.core.database.entity.ThemePresetEntity
import dev.orbit.launcher.core.database.entity.UsageEventEntity

@Database(
    entities = [
        InstalledAppEntity::class,
        UsageEventEntity::class,
        ThemePresetEntity::class,
        GestureBindingEntity::class,
        FocusProfileEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class OrbitDatabase : RoomDatabase() {
    abstract fun installedAppDao(): InstalledAppDao
    abstract fun usageEventDao(): UsageEventDao
    abstract fun themePresetDao(): ThemePresetDao
    abstract fun gestureBindingDao(): GestureBindingDao
    abstract fun focusProfileDao(): FocusProfileDao
}
