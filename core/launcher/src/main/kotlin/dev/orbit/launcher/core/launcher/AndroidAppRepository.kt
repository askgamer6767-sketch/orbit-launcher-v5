package dev.orbit.launcher.core.launcher

import android.content.Context
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.orbit.launcher.core.database.OrbitDatabase
import dev.orbit.launcher.core.database.entity.toEntity
import dev.orbit.launcher.core.database.entity.toModel
import dev.orbit.launcher.core.domain.AppRepository
import dev.orbit.launcher.core.model.InstalledApp
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AndroidAppRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: OrbitDatabase,
    private val installedAppReader: InstalledAppReader,
) : AppRepository {
    private val appDao = database.installedAppDao()
    private val usageDao = database.usageEventDao()

    override fun observeInstalledApps(): Flow<List<InstalledApp>> =
        appDao.observeVisibleApps().map { entities -> entities.map { it.toModel() } }

    override suspend fun refreshInstalledApps() = withContext(Dispatchers.IO) {
        val installedApps = installedAppReader.readInstalledLaunchableApps()
        appDao.upsertAll(installedApps.map { it.toEntity() })
        if (installedApps.isNotEmpty()) {
            appDao.deleteMissing(installedApps.map { it.stableId })
        }
    }

    override suspend fun launchApp(app: InstalledApp): Boolean = withContext(Dispatchers.Main) {
        val launched = runCatching {
            ContextCompat.startActivity(context, installedAppReader.buildLaunchIntent(app), null)
        }.isSuccess
        if (launched) {
            recordLaunch(app)
        }
        launched
    }

    override suspend fun recordLaunch(app: InstalledApp) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        appDao.markLaunched(app.stableId, now)
        usageDao.insert(
            dev.orbit.launcher.core.database.entity.UsageEventEntity(
                stableAppId = app.stableId,
                eventType = "launch",
                occurredAtEpochMillis = now,
            ),
        )
    }
}
