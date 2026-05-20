package dev.orbit.launcher.core.launcher

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class OrbitWidgetHostController @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val appWidgetManager = AppWidgetManager.getInstance(context)
    private val appWidgetHost = AppWidgetHost(context, HOST_ID)

    fun startListening() {
        appWidgetHost.startListening()
    }

    fun stopListening() {
        appWidgetHost.stopListening()
    }

    fun allocateWidgetId(): Int = appWidgetHost.allocateAppWidgetId()

    fun canBindWidget(appWidgetId: Int, providerPackage: String): Boolean =
        appWidgetManager.installedProviders.any {
            it.provider.packageName == providerPackage && appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, it.provider)
        }

    private companion object {
        const val HOST_ID = 2077
    }
}
