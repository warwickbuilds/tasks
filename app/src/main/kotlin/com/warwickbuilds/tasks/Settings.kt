package com.warwickbuilds.tasks

import android.content.Context
import androidx.core.content.edit
import com.warwickbuilds.tasks.core.TaskWidgetChoice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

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

    /** The day the Today list belongs to. Null until the app first runs this version. */
    var todayListDay: LocalDate?
        get() = prefs.getString(KEY_TODAY_DAY, null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        set(value) = prefs.edit(commit = true) { putString(KEY_TODAY_DAY, value?.toString()) }

    private val _askToBringBack = MutableStateFlow(prefs.getBoolean(KEY_ASK_BRING_BACK, true))

    /** Whether the first open of a day offers to bring back yesterday's unfinished Today tasks. */
    val askToBringBack: StateFlow<Boolean> = _askToBringBack.asStateFlow()

    fun setAskToBringBack(on: Boolean) {
        prefs.edit { putBoolean(KEY_ASK_BRING_BACK, on) }
        _askToBringBack.value = on
        if (!on) setBringBack(emptyList())
    }

    private val _bringBack = MutableStateFlow(readBringBack())

    /** Ids of tasks that were still open in Today when the day ended, to offer back. */
    val bringBack: StateFlow<List<String>> = _bringBack.asStateFlow()

    fun setBringBack(ids: List<String>) {
        prefs.edit { putString(KEY_BRING_BACK, ids.joinToString("\n")) }
        _bringBack.value = ids
    }

    private fun readBringBack(): List<String> =
        prefs.getString(KEY_BRING_BACK, null).orEmpty().split("\n").filter { it.isNotBlank() }

    fun setWallpaperColours(on: Boolean) {
        prefs.edit { putBoolean(KEY_WALLPAPER, on) }
        _wallpaperColours.value = on
    }

    private companion object {
        const val KEY_GROUP = "last_group"
        const val KEY_WALLPAPER = "wallpaper_colours"
        const val KEY_TASK_WIDGET = "task_widget_"
        const val KEY_TODAY_DAY = "today_list_day"
        const val KEY_ASK_BRING_BACK = "ask_bring_back"
        const val KEY_BRING_BACK = "bring_back_ids"
    }
}
