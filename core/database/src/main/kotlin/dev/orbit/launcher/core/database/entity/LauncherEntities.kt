package dev.orbit.launcher.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usage_events")
data class UsageEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stableAppId: String,
    val eventType: String,
    val occurredAtEpochMillis: Long,
)

@Entity(tableName = "theme_presets")
data class ThemePresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val primaryColor: Long,
    val secondaryColor: Long,
    val surfaceColor: Long,
    val mode: String,
    val shapeStyle: String,
    val motionStyle: String,
    val iconScale: Float,
    val blurEnabled: Boolean,
    val glassOpacity: Float,
)

@Entity(tableName = "gesture_bindings")
data class GestureBindingEntity(
    @PrimaryKey val gesture: String,
    val actionType: String,
    val actionPayload: String,
    val enabled: Boolean,
)

@Entity(tableName = "focus_profiles")
data class FocusProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val allowedCategories: String,
    val mutedPackages: String,
    val pomodoroMinutes: Int,
    val enabled: Boolean,
)
