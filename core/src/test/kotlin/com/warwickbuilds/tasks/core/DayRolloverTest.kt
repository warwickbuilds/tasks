package com.warwickbuilds.tasks.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class DayRolloverTest {
    private val today = LocalDate.of(2026, 12, 4)
    private val utc = ZoneOffset.UTC
    private fun millis(day: LocalDate, hour: Int) = day.atTime(hour, 0).toInstant(utc).toEpochMilli()
    private fun task(id: String, created: Long, vararg tags: String, done: Long? = null, due: LocalDate? = null, pinned: Boolean = false) =
        Task(id, "Task $id", createdAt = created, tagIds = tags.toSet(), completedAt = done, dueDate = due, pinned = pinned)

    @Test fun onlyALaterDayIsANewDay() {
        assertFalse("first run keeps the list", DayRollover.isNewDay(null, today))
        assertFalse(DayRollover.isNewDay(today, today))
        assertFalse("clock moved back", DayRollover.isNewDay(today, today.minusDays(1)))
        assertTrue(DayRollover.isNewDay(today.minusDays(1), today))
        assertTrue(DayRollover.isNewDay(today.minusDays(5), today))
    }

    @Test fun unfinishedTodayIsOpenTodayTasksNewestFirst() {
        val tasks = listOf(
            task("old", 1, "today"),
            task("new", 3, "today", "books"),
            task("done", 4, "today", done = 10),
            task("other", 5, "books"),
        )
        assertEquals(listOf("new", "old"), DayRollover.unfinishedToday(tasks))
    }

    @Test fun choicesSkipGoneDoneAndAlreadyBackTasks() {
        val tasks = listOf(
            task("a", 1),
            task("b", 2, done = 10),
            task("c", 3, "today"),
            task("d", 4, "books"),
        )
        assertEquals(listOf("d", "a"), DayRollover.choices(listOf("d", "gone", "a", "b", "c"), tasks).map { it.id })
    }

    @Test fun doneOnUsesTheLocalDay() {
        val lateEvening = task("x", 1, done = LocalDate.of(2026, 12, 3).atTime(23, 30).toInstant(utc).toEpochMilli())
        assertEquals(LocalDate.of(2026, 12, 3), DayRollover.doneOn(lateEvening, utc))
        assertEquals(LocalDate.of(2026, 12, 4), DayRollover.doneOn(lateEvening, ZoneOffset.ofHours(2)))
        assertNull(DayRollover.doneOn(task("open", 1), utc))
    }

    @Test fun nextDayStartIsLocalMidnight() {
        val zone = ZoneId.of("Pacific/Auckland")
        val now = Instant.parse("2026-12-04T04:39:00Z") // 17:39 on 4 Dec in Auckland
        assertEquals(Instant.parse("2026-12-04T11:00:00Z"), DayRollover.nextDayStart(now, zone))
    }

    @Test fun widgetKeepsTasksTickedTodayInPlace() {
        val tasks = listOf(
            task("open", 1, "today"),
            task("tickedToday", 2, "today", done = millis(today, 9)),
            task("tickedYesterday", 3, "today", done = millis(today.minusDays(1), 20)),
            task("dueTickedToday", 4, due = today, done = millis(today, 10)),
            task("otherTicked", 5, "books", done = millis(today, 11)),
        )
        assertEquals(listOf("dueTickedToday", "tickedToday", "open"), Grouping.widgetTasks(tasks, today, utc).map { it.id })
    }

    @Test fun pinnedStaysFirstOnTheWidget() {
        val tasks = listOf(task("t", 2, "today", done = millis(today, 9)), task("pin", 1, "books", pinned = true))
        assertEquals(listOf("pin", "t"), Grouping.widgetTasks(tasks, today, utc).map { it.id })
    }
}
