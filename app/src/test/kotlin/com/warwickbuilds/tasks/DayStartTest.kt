package com.warwickbuilds.tasks

import androidx.test.core.app.ApplicationProvider
import com.warwickbuilds.tasks.core.StarterTags
import com.warwickbuilds.tasks.data.TaskRepository
import com.warwickbuilds.tasks.data.TasksDatabase
import com.warwickbuilds.tasks.lib.DayStart
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = android.app.Application::class)
class DayStartTest {
    private lateinit var db: TasksDatabase
    private lateinit var repo: TaskRepository
    private lateinit var settings: Settings
    private var day = LocalDate.of(2026, 12, 4)
    private var now = 1_000L

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        context.getSharedPreferences("settings", 0).edit().clear().commit()
        db = TasksDatabase.build(context, inMemory = true)
        repo = TaskRepository(db, clock = { now++ })
        settings = Settings(context)
    }

    @After fun tearDown() = db.close()

    private suspend fun inToday(id: String) = StarterTags.TODAY_ID in repo.task(id)!!.tagIds

    @Test fun firstRunKeepsTodayThenNextDayStartsEmpty() = runTest {
        val dayStart = DayStart(repo, settings) { day }
        val open = repo.quickAdd("Open", setOf(StarterTags.TODAY_ID))!!
        val ticked = repo.quickAdd("Ticked", setOf(StarterTags.TODAY_ID))!!
        repo.setDone(ticked.id, true)

        dayStart.check()
        assertTrue("first run leaves Today alone", inToday(open.id))
        assertEquals(emptyList<String>(), settings.bringBack.value)

        dayStart.check()
        assertTrue("same day changes nothing", inToday(open.id))

        day = day.plusDays(1)
        dayStart.check()
        assertFalse(inToday(open.id))
        assertFalse(inToday(ticked.id))
        assertEquals(listOf(open.id), settings.bringBack.value)
        assertEquals(day, settings.todayListDay)

        repo.addToToday(settings.bringBack.value + "gone")
        assertTrue(inToday(open.id))
    }

    @Test fun noOfferWhenTurnedOff() = runTest {
        val dayStart = DayStart(repo, settings) { day }
        settings.setAskToBringBack(false)
        repo.quickAdd("Open", setOf(StarterTags.TODAY_ID))
        dayStart.check()
        day = day.plusDays(1)
        dayStart.check()
        assertEquals(emptyList<String>(), settings.bringBack.value)
        assertTrue(repo.allTasks().none { StarterTags.TODAY_ID in it.tagIds })
    }
}
