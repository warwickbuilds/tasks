package com.warwickbuilds.tasks

import android.content.Context
import androidx.core.content.edit
import com.warwickbuilds.tasks.core.TaskWidgetChoice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Small on-device preferences. Nothing here leaves the phone. */
class Settings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _wallpaperColours = MutableStateFlow(prefs.getBoolean(KEY_WALLPAPER, false))
    val wallpaperColours: StateFlow<Boolean> = _wallpaperColours.asStateFlow()

    var lastGroup: String?
        get() = prefs.getString(KEY_GROUP, null)
        set(value) = prefs.edit { putString(KEY_GROUP, value) }

    /** Bumps whenever a single-task widget's choice changes, so a running widget redraws. */
    private val _taskWidgetChanges = MutableStateFlow(0)
    val taskWidgetChanges: StateFlow<Int> = _taskWidgetChanges.asStateFlow()

    /** Which task the single-task widget [appWidgetId] shows. Defaults to the pinned task. */
    fun taskWidgetChoice(appWidgetId: Int): TaskWidgetChoice =
        TaskWidgetChoice.decode(prefs.getString(taskWidgetKey(appWidgetId), null))

    fun setTaskWidgetChoice(appWidgetId: Int, choice: TaskWidgetChoice) {
        prefs.edit { putString(taskWidgetKey(appWidgetId), choice.encode()) }
        _taskWidgetChanges.value++
    }

    fun forgetTaskWidget(appWidgetId: Int) {
        prefs.edit { remove(taskWidgetKey(appWidgetId)) }
    }

    private fun taskWidgetKey(appWidgetId: Int) = "$KEY_TASK_WIDGET$appWidgetId"

    fun setWallpaperColours(on: Boolean) {
        prefs.edit { putBoolean(KEY_WALLPAPER, on) }
        _wallpaperColours.value = on
    }

    private companion object {
        const val KEY_GROUP = "last_group"
        const val KEY_WALLPAPER = "wallpaper_colours"
        const val KEY_TASK_WIDGET = "task_widget_"
    }
}
