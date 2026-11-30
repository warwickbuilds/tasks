package com.warwickbuilds.tasks.ui.task

import com.warwickbuilds.tasks.core.Drafts
import com.warwickbuilds.tasks.core.Task
import com.warwickbuilds.tasks.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.time.LocalDate

/** What the editor holds right now. */
data class Draft(
    val title: String,
    val description: String,
    val dueDate: LocalDate?,
    val pinned: Boolean,
    val tagIds: Set<String>,
)

/**
 * Writes the editor's drafts to the database one at a time, in order, on the app's scope,
 * so a save still finishes after the editor has closed and an older save never lands after a newer one.
 * Each save starts from the task as it is in the database now, so a checklist ticked on a widget
 * or Mark done elsewhere isn't undone by the editor.
 */
class DraftSaver(scope: CoroutineScope, private val repo: TaskRepository, private val base: Task, private val isNew: Boolean) {
    private class Job(val draft: Draft, val final: Boolean)

    private val queue = Channel<Job>(Channel.UNLIMITED)

    /** The last draft handed over, so the editor can skip saves that change nothing. */
    var lastQueued: Draft? = null
        private set

    init {
        scope.launch {
            for (job in queue) runCatching { write(job) }
        }
    }

    private var queuedAny = false

    /** Records [draft] as already in the database (the task as it was opened), without writing it. */
    fun markSaved(draft: Draft) {
        lastQueued = draft
    }

    /**
     * Queues [draft] unless it's what was last saved. [final] is the save on leaving the editor,
     * which also applies `#tags` typed in the title, so it runs whenever anything was saved before.
     */
    fun save(draft: Draft, final: Boolean) {
        if (draft == lastQueued && !(final && queuedAny)) return
        lastQueued = draft
        queuedAny = true
        queue.trySend(Job(draft, final))
    }

    /** No more saves; queued ones still finish. */
    fun close() {
        queue.close()
    }

    private suspend fun write(job: Job) {
        val d = job.draft
        val current = repo.task(base.id)
        if (isNew && d.title.isBlank() && d.description.isBlank()) {
            // A new task emptied again before you left: don't keep a blank task.
            if (job.final && current != null) repo.delete(base.id)
            return
        }
        val title = Drafts.resolveTitle(d.title, d.description, current?.title) ?: return
        val task = (current ?: base).copy(
            title = title,
            description = d.description.trimEnd(),
            dueDate = d.dueDate,
            pinned = d.pinned,
            tagIds = d.tagIds,
        )
        repo.save(task, parseTags = job.final)
    }
}
