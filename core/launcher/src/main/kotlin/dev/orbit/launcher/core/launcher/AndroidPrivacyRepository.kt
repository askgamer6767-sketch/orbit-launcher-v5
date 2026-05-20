package dev.orbit.launcher.core.launcher

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.orbit.launcher.core.domain.PrivacyRepository
import dev.orbit.launcher.core.model.PermissionKind
import dev.orbit.launcher.core.model.PrivacyPermissionState
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AndroidPrivacyRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : PrivacyRepository {
    override fun observePermissionStates(): Flow<List<PrivacyPermissionState>> = flow {
        emit(
            listOf(
                state(
                    PermissionKind.CONTACTS,
                    "Contacts search",
                    "Adds people to universal search after explicit permission.",
                    hasPermission(Manifest.permission.READ_CONTACTS),
                    "Search contacts",
                ),
                state(
                    PermissionKind.FILES,
                    "File search",
                    "Uses Android document pickers and scoped storage surfaces.",
                    false,
                    "Search files",
                ),
                state(
                    PermissionKind.USAGE_STATS,
                    "Usage insights",
                    "Improves private app predictions from local usage access.",
                    hasUsageStatsAccess(),
                    "App prediction and focus analytics",
                ),
                state(
                    PermissionKind.NOTIFICATIONS,
                    "Notification minimizer",
                    "Requires notification listener access before it can summarize alerts.",
                    false,
                    "Notification minimizer",
                ),
                state(
                    PermissionKind.WIDGET_BINDING,
                    "Widget binding",
                    "Uses Android's widget picker flow before placing widgets.",
                    false,
                    "Home widgets",
                ),
                state(
                    PermissionKind.APP_LOCK,
                    "App lock",
                    "Requires a future accessibility or device credential integration.",
                    false,
                    "Hidden apps and vault",
                ),
                state(
                    PermissionKind.CLOUD_SYNC,
                    "Optional cloud sync",
                    "Disabled by default. Local backups work without any network.",
                    false,
                    "Multi-device backup",
                ),
            ),
        )
    }

    private fun state(
        kind: PermissionKind,
        title: String,
        description: String,
        granted: Boolean,
        requiredFor: String,
    ) = PrivacyPermissionState(kind, title, description, granted, requiredFor)

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    private fun hasUsageStatsAccess(): Boolean {
        val appOpsManager = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOpsManager.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
