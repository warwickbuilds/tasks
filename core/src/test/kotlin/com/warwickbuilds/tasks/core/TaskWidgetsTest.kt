package com.warwickbuilds.tasks.core

import org.junit.Assert.assertEquals
import org.junit.Test

class TaskWidgetsTest {
    private fun task(id: String, created: Long, pinned: Boolean = false, done: Long? = null) =
        Task(id, "Task $id", createdAt = created, pinned = pinned, completedAt = done)

    @Test fun choiceRoundTrips() {
        assertEquals(TaskWidgetChoice.Pinned, TaskWidgetChoice.decode(TaskWidgetChoice.Pinned.encode()))
        val specific = TaskWidgetChoice.Specific("abc-123")
        assertEquals(specific, TaskWidgetChoice.decode(specific.encode()))
    }

    @Test fun missingOrUnknownChoiceDefaultsToPinned() {
        assertEquals(TaskWidgetChoice.Pinned, TaskWidgetChoice.decode(null))
        assertEquals(TaskWidgetChoice.Pinned, TaskWidgetChoice.decode(""))
        assertEquals(TaskWidgetChoice.Pinned, TaskWidgetChoice.decode("task:"))
        assertEquals(TaskWidgetChoice.Pinned, TaskWidgetChoice.decode("something else"))
    }

    @Test fun pinnedFollowsTheOpenPinnedTask() {
        val tasks = listOf(task("a", 1), task("b", 2, pinned = true))
        assertEquals(TaskWidgetContent.Show(tasks[1]), TaskWidgets.resolve(tasks, TaskWidgetChoice.Pinned))
    }

    @Test fun pinnedWithNothingPinned() {
        val tasks = listOf(task("a", 1), task("b", 2, pinned = true, done = 5))
        assertEquals(TaskWidgetContent.NothingPinned, TaskWidgets.resolve(tasks, TaskWidgetChoice.Pinned))
        assertEquals(TaskWidgetContent.NothingPinned, TaskWidgets.resolve(emptyList(), TaskWidgetChoice.Pinned))
    }

    @Test fun specificShowsThatTaskEvenWhenDone() {
        val done = task("a", 1, done = 9)
        assertEquals(TaskWidgetContent.Show(done), TaskWidgets.resolve(listOf(done), TaskWidgetChoice.Specific("a")))
    }

    @Test fun specificTaskDeleted() {
        assertEquals(TaskWidgetContent.Missing, TaskWidgets.resolve(listOf(task("b", 1)), TaskWidgetChoice.Specific("a")))
    }

    @Test fun choicesArePinnedThenNewestAndSkipDone() {
        val tasks = listOf(task("old", 1), task("new", 3), task("pin", 2, pinned = true), task("done", 4, done = 10))
        assertEquals(listOf("pin", "new", "old"), TaskWidgets.choices(tasks).map { it.id })
    }
}
