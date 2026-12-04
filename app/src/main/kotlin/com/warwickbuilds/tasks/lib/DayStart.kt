package com.warwickbuilds.tasks.lib

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.warwickbuilds.tasks.Settings
import com.warwickbuilds.tasks.core.DayRollover
import com.warwickbuilds.tasks.data.TaskRepository
import com.warwickbuilds.tasks.tasksApp
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Gives each day an empty Today list. Runs when the app comes to the front, when the widget
 * redraws, and from a quiet alarm just after midnight. Only the first run on a new day does
 * anything: it takes the Today tag off every task and remembers the unfinished ones.
 */
class DayStart(
    private val repository: TaskRepository,
    private val settings: Settings,
    private val today: () -> LocalDate = LocalDate::now,
) {
    private val mutex = Mutex()

    /**
     * If a check is already running this returns straight away: the running one's write
     * refreshes the widget, which would otherwise wait on itself.
     */
    suspend fun check() {
        if (!mutex.tryLock()) return
        try {
            val day = today()
            val last = settings.todayListDay
            // First run of this version keeps whatever is in Today now.
            if (last != null && !DayRollover.isNewDay(last, day)) return
            settings.todayListDay = day
            if (last == null) return
            val unfinished = repository.startNewDay()
            settings.setBringBack(if (settings.askToBringBack.value) unfinished else emptyList())
        } finally {
            mutex.unlock()
        }
    }

    companion object {
        /**
         * Sets a quiet (non-waking) alarm for just after the next midnight, so the widget is
         * cleared when the phone is next used. Needs no exact-alarm permission.
         */
        fun scheduleNext(context: Context) {
            val alarms = context.getSystemService(AlarmManager::class.java) ?: return
            val at = DayRollover.nextDayStart(Instant.now(), ZoneId.systemDefault()).toEpochMilli() + 5_000
            val intent = PendingIntent.getBroadcast(
                context,
                0,
                Intent(context, DayStartReceiver::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            alarms.set(AlarmManager.RTC, at, intent)
        }
    }
}

/** Runs [DayStart] just after midnight, redraws the widgets and sets the next alarm. */
class DayStartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val app = context.tasksApp
        app.appScope.launch {
            try {
                app.dayStart.check()
                com.warwickbuilds.tasks.widget.Widgets.refresh(context)
                DayStart.scheduleNext(context)
            } finally {
                pending.finish()
            }
        }
    }
}
