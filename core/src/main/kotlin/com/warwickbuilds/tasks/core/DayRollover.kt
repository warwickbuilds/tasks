package com.warwickbuilds.tasks.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Each day starts with an empty Today list. The first time the app or widget wakes up on a
 * new day, the Today tag comes off every task. The tasks that were still open in Today are
 * remembered, so the app can offer to bring them back.
 */
object DayRollover {

    /** True when [today] is a later day than the one the Today list belongs to. Never on first run. */
    fun isNewDay(lastDay: LocalDate?, today: LocalDate): Boolean = lastDay != null && today.isAfter(lastDay)

    /** The open tasks tagged Today, newest first: the ones to offer back tomorrow. */
    fun unfinishedToday(tasks: List<Task>): List<String> = tasks
        .filter { !it.isDone && StarterTags.TODAY_ID in it.tagIds }
        .sortedByDescending { it.createdAt }
        .map { it.id }

    /**
     * Which of yesterday's unfinished tasks to offer back, in their saved order: still there,
     * still open and not already back in Today.
     */
    fun choices(ids: List<String>, tasks: List<Task>): List<Task> {
        val byId = tasks.associateBy { it.id }
        return ids.mapNotNull { byId[it] }.filter { !it.isDone && StarterTags.TODAY_ID !in it.tagIds }
    }

    /** The local day a task was ticked off on, or null if it's open. */
    fun doneOn(task: Task, zone: ZoneId): LocalDate? =
        task.completedAt?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }

    /** The first moment of the day after [now], when the next rollover is due. */
    fun nextDayStart(now: Instant, zone: ZoneId): Instant =
        now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant()
}
