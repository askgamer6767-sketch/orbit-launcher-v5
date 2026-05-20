package dev.orbit.launcher.core.launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.orbit.launcher.core.common.AppCategoryClassifier
import dev.orbit.launcher.core.model.InstalledApp
import javax.inject.Inject

class InstalledAppReader @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun readInstalledLaunchableApps(): List<InstalledApp> {
        val packageManager = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager
            .queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .mapNotNull { resolveInfo ->
                val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
                val label = resolveInfo.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                    .ifBlank { activityInfo.packageName }
                val installTime = runCatching {
                    packageManager.getPackageInfo(activityInfo.packageName, 0).firstInstallTime
                }.getOrDefault(0L)
                InstalledApp(
                    packageName = activityInfo.packageName,
                    activityName = activityInfo.name,
                    label = label,
                    category = AppCategoryClassifier.classify(label, activityInfo.packageName),
                    installEpochMillis = installTime,
                )
            }
            .distinctBy { it.stableId }
            .sortedBy { it.label.lowercase() }
    }

    fun buildLaunchIntent(app: InstalledApp): Intent =
        Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(app.packageName, app.activityName))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
}
