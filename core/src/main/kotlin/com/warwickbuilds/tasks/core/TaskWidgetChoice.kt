package com.warwickbuilds.tasks.core

/**
 * Which task a single-task home-screen widget shows. Each widget keeps its own choice.
 * [Pinned] follows whichever task is pinned right now; [Specific] sticks to one task.
 */
sealed interface TaskWidgetChoice {
    data object Pinned : TaskWidgetChoice
    data class Specific(val taskId: String) : TaskWidgetChoice

    /** How the choice is stored on the phone (per widget, in app preferences). */
    fun encode(): String = when (this) {
        Pinned -> PINNED
        is Specific -> "$TASK_PREFIX$taskId"
    }

    companion object {
        private const val PINNED = "pinned"
        private const val TASK_PREFIX = "task:"

        /** Reads a stored choice. Anything missing or unknown means [Pinned], the default. */
        fun decode(value: String?): TaskWidgetChoice =
            if (value != null && value.startsWith(TASK_PREFIX) && value.length > TASK_PREFIX.length) {
                Specific(value.removePrefix(TASK_PREFIX))
            } else {
                Pinned
            }
    }
}

/** What a single-task widget should draw. */
sealed interface TaskWidgetContent {
    data class Show(val task: Task) : TaskWidgetContent

    /** Following the pinned task, but nothing is pinned. */
    data object NothingPinned : TaskWidgetContent

    /** The chosen task was deleted. */
    data object Missing : TaskWidgetContent
}

object TaskWidgets {
    /** The task the widget shows for [choice]. A finished task still shows, so you can see what it was. */
    fun resolve(tasks: List<Task>, choice: TaskWidgetChoice): TaskWidgetContent = when (choice) {
        TaskWidgetChoice.Pinned ->
            tasks.firstOrNull { it.pinned && !it.isDone }?.let { TaskWidgetContent.Show(it) } ?: TaskWidgetContent.NothingPinned
        is TaskWidgetChoice.Specific ->
            tasks.firstOrNull { it.id == choice.taskId }?.let { TaskWidgetContent.Show(it) } ?: TaskWidgetContent.Missing
    }

    /** Tasks offered when setting up the widget: open ones, pinned first, then newest first. */
    fun choices(tasks: List<Task>): List<Task> =
        tasks.filter { !it.isDone }.sortedWith(compareByDescending<Task> { it.pinned }.thenByDescending { it.createdAt })
}
