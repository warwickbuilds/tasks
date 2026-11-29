package com.warwickbuilds.tasks.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.material3.ColorProviders
import com.warwickbuilds.tasks.ui.theme.CalmDark
import com.warwickbuilds.tasks.ui.theme.CalmLight

/** The app's own calm palette for widgets, used unless "wallpaper colours" is on (Android 12+). */
internal val CalmWidgetColors = ColorProviders(light = CalmLight, dark = CalmDark)

object Widgets {
    /** Redraws every home-screen widget. Runs after each database write. */
    suspend fun refresh(context: Context) {
        TodayWidget.refresh(context)
        TaskWidget.refresh(context)
    }

    /**
     * Redraws each widget placed from [receiver] with [widget].
     *
     * Glance's own `updateAll` finds widgets by the widget class's name. In a minified release
     * build R8 can merge [TodayWidget] and [TaskWidget] into one class, so `updateAll` matched
     * both kinds and drew the Today list over the single-task widget after every edit. Asking
     * Android for the ids placed from each receiver can't mix them up.
     */
    internal suspend fun update(context: Context, receiver: Class<out GlanceAppWidgetReceiver>, widget: GlanceAppWidget) {
        val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, receiver))
        val glance = GlanceAppWidgetManager(context)
        ids.forEach { appWidgetId ->
            runCatching { glance.getGlanceIdBy(appWidgetId) }.getOrNull()?.let { widget.update(context, it) }
        }
    }
}
