package com.warwickbuilds.tasks.widget

import android.content.Context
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
}
