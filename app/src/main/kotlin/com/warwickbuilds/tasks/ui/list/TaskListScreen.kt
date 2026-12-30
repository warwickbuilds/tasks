package com.warwickbuilds.tasks.ui.list

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today as OutlinedToday
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.warwickbuilds.tasks.core.DayRollover
import com.warwickbuilds.tasks.core.Group
import com.warwickbuilds.tasks.core.Grouping
import com.warwickbuilds.tasks.core.Markdown
import com.warwickbuilds.tasks.core.MdBlock
import com.warwickbuilds.tasks.core.StarterTags
import com.warwickbuilds.tasks.core.Tag
import com.warwickbuilds.tasks.core.Task
import com.warwickbuilds.tasks.tasksApp
import com.warwickbuilds.tasks.ui.components.ConfirmDialog
import com.warwickbuilds.tasks.ui.components.DueText
import com.warwickbuilds.tasks.ui.components.MarkdownView
import com.warwickbuilds.tasks.ui.components.NameDialog
import com.warwickbuilds.tasks.ui.components.TagPickerDialog
import com.warwickbuilds.tasks.ui.components.TaskCheck
import com.warwickbuilds.tasks.ui.components.rememberToday
import com.warwickbuilds.tasks.ui.theme.tagTone
import kotlinx.coroutines.launch
import java.time.LocalDate

/** A request to open the quick-add sheet, e.g. from the widget's "+" (with the Today tag). */
data class QuickAddRequest(val tagId: String?, val nonce: Long = System.nanoTime())

/** A request to show one group, e.g. All when the widget is tapped. */
data class GroupRequest(val key: String, val nonce: Long = System.nanoTime())

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskListScreen(
    quickAddRequest: QuickAddRequest?,
    onQuickAddHandled: () -> Unit,
    openGroupRequest: GroupRequest?,
    onOpenGroupHandled: () -> Unit,
    onOpenTask: (String) -> Unit,
    onNewTaskFull: (title: String, tagId: String?) -> Unit,
    onOpenSettings: () -> Unit,
    onManageTags: () -> Unit,
) {
    val app = LocalContext.current.tasksApp
    val repo = app.repository
    val tasks by repo.tasks.collectAsStateWithLifecycle(initialValue = null)
    val tags by repo.tags.collectAsStateWithLifecycle(initialValue = emptyList())
    val today = rememberToday()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    val groups = remember(tags) { Grouping.groups(tags) }
    val initialPage = remember { groups.indexOf(Group.fromKey(app.settings.lastGroup)).coerceAtLeast(0) }
    val pager = rememberPagerState(initialPage = initialPage) { groups.size }
    val currentGroup = groups.getOrElse(pager.currentPage) { Group.All }

    // Tags load a moment after the first frame; jump to the remembered group once they're in.
    var restored by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(groups) {
        if (!restored && tags.isNotEmpty()) {
            val page = groups.indexOf(Group.fromKey(app.settings.lastGroup))
            if (page > 0) pager.scrollToPage(page)
            restored = true
        }
    }
    LaunchedEffect(currentGroup) { if (restored) app.settings.lastGroup = currentGroup.key }

    var quickAddFor by remember { mutableStateOf<QuickAddRequest?>(null) }
    LaunchedEffect(quickAddRequest) {
        if (quickAddRequest != null) {
            quickAddRequest.tagId?.let { id ->
                val page = groups.indexOf(Group.ByTag(id))
                if (page >= 0) pager.scrollToPage(page)
            }
            quickAddFor = quickAddRequest
            onQuickAddHandled()
        }
    }

    LaunchedEffect(openGroupRequest, restored) {
        // Wait until the remembered group is restored, or it would jump back over this one.
        if (openGroupRequest != null && restored) {
            val page = groups.indexOf(Group.fromKey(openGroupRequest.key))
            if (page >= 0) pager.scrollToPage(page)
            onOpenGroupHandled()
        }
    }

    // On the first open of a new day, offer back the tasks left unfinished in yesterday's Today.
    val bringBackIds by app.settings.bringBack.collectAsStateWithLifecycle()
    val bringBack = remember(bringBackIds, tasks) {
        tasks?.let { DayRollover.choices(bringBackIds, it) }.orEmpty()
    }
    LaunchedEffect(bringBackIds, tasks) {
        // Nothing left to offer (all done, deleted or already back): forget the list quietly.
        if (bringBackIds.isNotEmpty() && tasks != null && bringBack.isEmpty()) app.settings.setBringBack(emptyList())
    }

    var menuTask by remember { mutableStateOf<Task?>(null) }
    var tagsForTask by remember { mutableStateOf<Task?>(null) }
    var confirmClearToday by remember { mutableStateOf(false) }
    var confirmDeleteDone by remember { mutableStateOf(false) }
    var addingTag by remember { mutableStateOf(false) }

    fun runWrite(block: suspend () -> Unit) {
        app.appScope.launch { block() }
    }

    fun deleteWithUndo(task: Task) {
        scope.launch {
            val removed = repo.delete(task.id) ?: return@launch
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar("Task deleted", actionLabel = "Undo", duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) repo.restore(removed)
        }
    }

    fun completeWithUndo(task: Task) {
        runWrite { repo.setDone(task.id, !task.isDone) }
        if (!task.isDone) {
            scope.launch {
                val result = snackbar.showSnackbar("Done", actionLabel = "Undo", duration = SnackbarDuration.Short)
                if (result == SnackbarResult.ActionPerformed) {
                    repo.setDone(task.id, false)
                    if (task.pinned) repo.setPinned(task.id, true)
                }
            }
        }
    }

    /** Swipe right: adds the task to Today, or takes it out if it's already tagged Today. */
    fun toggleTodayWithUndo(task: Task) {
        val adding = StarterTags.TODAY_ID !in task.tagIds
        runWrite { repo.setTag(task.id, StarterTags.TODAY_ID, adding) }
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(
                if (adding) "Added to Today" else "Removed from Today",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) repo.setTag(task.id, StarterTags.TODAY_ID, !adding)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { quickAddFor = QuickAddRequest((currentGroup as? Group.ByTag)?.tagId) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New task") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Tasks", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onOpenSettings,
                    colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) { Icon(Icons.Outlined.Settings, contentDescription = "Settings") }
            }

            ChipRow(
                groups = groups,
                tags = tags,
                selected = pager.currentPage,
                onSelect = { scope.launch { pager.animateScrollToPage(it) } },
                onClearToday = { confirmClearToday = true },
                onManageTags = onManageTags,
                onAddTag = { addingTag = true },
            )

            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize(), key = { groups.getOrNull(it)?.key ?: it }) { page ->
                val group = groups.getOrElse(page) { Group.All }
                val all = tasks
                if (all != null) {
                    GroupPage(
                        group = group,
                        tasks = all,
                        tags = tags,
                        today = today,
                        onOpen = { onOpenTask(it.id) },
                        onToggleDone = { completeWithUndo(it) },
                        onLongPress = { menuTask = it },
                        onToggleCheck = { task, line -> runWrite { repo.toggleCheck(task.id, line) } },
                        onDeleteDone = { confirmDeleteDone = true },
                        onSwipeToday = { toggleTodayWithUndo(it) },
                        onSwipeDelete = { deleteWithUndo(it) },
                        onTodayButton = { toggleTodayWithUndo(it) },
                    )
                }
            }
        }
    }

    menuTask?.let { task ->
        TaskMenu(
            task = task,
            onDismiss = { menuTask = null },
            onPin = { runWrite { repo.setPinned(task.id, !task.pinned) } },
            onTags = { tagsForTask = task },
            onDelete = { deleteWithUndo(task) },
        )
    }

    tagsForTask?.let { t ->
        val live = tasks?.firstOrNull { it.id == t.id } ?: t
        TagPickerDialog(
            tags = tags,
            selected = live.tagIds,
            onToggle = { tagId, on -> runWrite { repo.setTag(t.id, tagId, on) } },
            onAddTag = { name -> runWrite { repo.setTag(t.id, repo.addTag(name).id, true) } },
            onDismiss = { tagsForTask = null },
        )
    }

    quickAddFor?.let { request ->
        QuickAddSheet(
            tags = tags,
            groupTagId = request.tagId,
            onAdd = { text -> runWrite { repo.quickAdd(text, setOfNotNull(request.tagId)) } },
            onMore = { text ->
                quickAddFor = null
                onNewTaskFull(text, request.tagId)
            },
            onDismiss = { quickAddFor = null },
        )
    }

    if (confirmClearToday) {
        ConfirmDialog(
            title = "Clear Today?",
            text = "This takes the Today tag off every task, for a fresh start. The tasks themselves stay. Tasks due today still show here.",
            confirm = "Clear Today",
            onConfirm = {
                confirmClearToday = false
                runWrite { repo.clearToday() }
            },
            onDismiss = { confirmClearToday = false },
        )
    }

    if (bringBack.isNotEmpty()) {
        BringBackDialog(
            tasks = bringBack,
            onAdd = { ids ->
                app.settings.setBringBack(emptyList())
                runWrite { repo.addToToday(ids) }
                val page = groups.indexOf(Group.ByTag(StarterTags.TODAY_ID))
                if (page >= 0) scope.launch { pager.animateScrollToPage(page) }
            },
            onDismiss = { app.settings.setBringBack(emptyList()) },
        )
    }

    if (confirmDeleteDone) {
        ConfirmDialog(
            title = "Delete done tasks?",
            text = "This deletes every finished task, in every group, for good. Export a backup first if you might want them back.",
            confirm = "Delete",
            onConfirm = {
                confirmDeleteDone = false
                runWrite { repo.deleteDone() }
            },
            onDismiss = { confirmDeleteDone = false },
        )
    }

    if (addingTag) {
        NameDialog(
            title = "New tag",
            initial = "",
            confirm = "Add",
            onConfirm = { name ->
                addingTag = false
                scope.launch {
                    val tag = repo.addTag(name)
                    val page = Grouping.groups(repo.allTags()).indexOf(Group.ByTag(tag.id))
                    if (page >= 0) {
                        // Wait for the chip row to catch up before moving to it.
                        kotlinx.coroutines.delay(150)
                        pager.animateScrollToPage(page)
                    }
                }
            },
            onDismiss = { addingTag = false },
        )
    }
}

/**
 * Every group on show at once: compact chips that wrap onto as many lines as they need,
 * so no tag hides off the edge of the screen.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun ChipRow(
    groups: List<Group>,
    tags: List<Tag>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onClearToday: () -> Unit,
    onManageTags: () -> Unit,
    onAddTag: () -> Unit,
) {
    val byId = tags.associateBy { it.id }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
    ) {
        groups.forEachIndexed { index, group ->
            key(group.key) {
                val label = when (group) {
                    Group.All -> "All"
                    Group.Due -> "Due"
                    is Group.ByTag -> byId[group.tagId]?.name ?: ""
                }
                var menu by remember { mutableStateOf(false) }
                Box {
                    GroupChip(
                        label = label,
                        selected = index == selected,
                        onClick = { onSelect(index) },
                        onLongClick = if (group is Group.ByTag) ({ menu = true }) else null,
                    )
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        if (group is Group.ByTag && group.tagId == StarterTags.TODAY_ID) {
                            DropdownMenuItem(text = { Text("Clear Today") }, onClick = {
                                menu = false
                                onClearToday()
                            })
                        }
                        DropdownMenuItem(text = { Text("Edit tags") }, onClick = {
                            menu = false
                            onManageTags()
                        })
                    }
                }
            }
        }
        Box(
            Modifier
                .height(CHIP_HEIGHT)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                .combinedClickable(onClickLabel = "Add a tag", onClick = onAddTag)
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add a tag", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Compact chips so the whole set usually fits on two or three short lines. */
private val CHIP_HEIGHT = 32.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupChip(label: String, selected: Boolean, onClick: () -> Unit, onLongClick: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier
            .height(CHIP_HEIGHT)
            .background(if (selected) colors.primary else colors.surfaceContainerLowest, shape)
            .then(if (selected) Modifier else Modifier.border(1.dp, colors.outlineVariant, shape))
            .combinedClickable(
                role = Role.Tab,
                onClick = onClick,
                onLongClickLabel = if (onLongClick != null) "Tag options" else null,
                onLongClick = onLongClick,
            )
            .semantics { this.selected = selected }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) colors.onPrimary else colors.onSurfaceVariant)
    }
}

@Composable
private fun GroupPage(
    group: Group,
    tasks: List<Task>,
    tags: List<Tag>,
    today: LocalDate,
    onOpen: (Task) -> Unit,
    onToggleDone: (Task) -> Unit,
    onLongPress: (Task) -> Unit,
    onToggleCheck: (Task, Int) -> Unit,
    onDeleteDone: () -> Unit,
    onSwipeToday: (Task) -> Unit,
    onSwipeDelete: (Task) -> Unit,
    onTodayButton: (Task) -> Unit,
) {
    // A one-tap Today button on each open task, except in Today itself (swipe to take one out).
    val todayButton = if (group == Group.ByTag(StarterTags.TODAY_ID)) null else onTodayButton
    val content = remember(tasks, group, today) { Grouping.content(tasks, group, today) }
    var showDone by rememberSaveable(group.key) { mutableStateOf(false) }
    val tagsById = remember(tags) { tags.associateBy { it.id } }
    val pinned = content.open.firstOrNull { it.pinned }
    val rest = content.open.filter { it.id != pinned?.id }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
    ) {
        if (content.open.isEmpty() && content.done.isEmpty()) {
            item(key = "empty") { EmptyState(group, tagsById) }
        }
        if (pinned != null) {
            item(key = "pinned-${pinned.id}") {
                PinnedCard(pinned, today, onOpen, onToggleDone, onLongPress, onToggleCheck)
            }
        }
        items(rest, key = { it.id }) { task ->
            SwipeableTask(task, onSwipeToday, onSwipeDelete) {
                TaskRow(task, group, tagsById, today, onOpen, onToggleDone, onLongPress, todayButton)
            }
        }
        if (content.done.isNotEmpty()) {
            item(key = "done-header") {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { showDone = !showDone }) {
                        Icon(if (showDone) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(if (showDone) "Hide done" else "Done", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.weight(1f))
                    if (showDone) {
                        TextButton(onClick = onDeleteDone) { Text("Delete done", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
            if (showDone) {
                items(content.done, key = { "done-${it.id}" }) { task ->
                    SwipeableTask(task, onSwipeToday, onSwipeDelete) {
                        TaskRow(task, group, tagsById, today, onOpen, onToggleDone, onLongPress)
                    }
                }
            }
        }
    }
}

/**
 * Swipe right to add a task to Today (or take it out), swipe left to delete it.
 * Both leave an Undo on the snackbar. Done tasks can only be swiped left.
 */
@Composable
private fun SwipeableTask(
    task: Task,
    onSwipeToday: (Task) -> Unit,
    onSwipeDelete: (Task) -> Unit,
    content: @Composable () -> Unit,
) {
    val inToday = StarterTags.TODAY_ID in task.tagIds
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onSwipeToday(task)
                    false // the row springs back; only its tags change
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    onSwipeDelete(task)
                    true
                }
                SwipeToDismissBoxValue.Settled -> true
            }
        },
        positionalThreshold = { distance -> distance * 0.35f },
    )
    SwipeToDismissBox(
        state = state,
        enableDismissFromStartToEnd = !task.isDone,
        backgroundContent = {
            val colors = MaterialTheme.colorScheme
            val toToday = state.dismissDirection == SwipeToDismissBoxValue.StartToEnd
            val toDelete = state.dismissDirection == SwipeToDismissBoxValue.EndToStart
            val container = when {
                toToday -> colors.primaryContainer
                toDelete -> colors.errorContainer
                else -> colors.background
            }
            val onContainer = if (toDelete) colors.onErrorContainer else colors.onPrimaryContainer
            Row(
                Modifier
                    .fillMaxSize()
                    .background(container, RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (toDelete) Arrangement.End else Arrangement.Start,
            ) {
                if (toToday) {
                    Icon(Icons.Default.Today, contentDescription = null, tint = onContainer)
                    Spacer(Modifier.width(10.dp))
                    Text(if (inToday) "Remove from Today" else "Add to Today", style = MaterialTheme.typography.labelLarge, color = onContainer)
                } else if (toDelete) {
                    Text("Delete", style = MaterialTheme.typography.labelLarge, color = onContainer)
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = onContainer)
                }
            }
        },
    ) {
        Box(
            Modifier
                .background(MaterialTheme.colorScheme.background)
                .semantics {
                    // Screen readers get the swipe actions from the actions menu.
                    customActions = listOfNotNull(
                        if (!task.isDone) {
                            CustomAccessibilityAction(if (inToday) "Remove from Today" else "Add to Today") { onSwipeToday(task); true }
                        } else null,
                        CustomAccessibilityAction("Delete") { onSwipeDelete(task); true },
                    )
                },
        ) { content() }
    }
}

@Composable
private fun EmptyState(group: Group, tags: Map<String, Tag>) {
    val text = when {
        group == Group.All -> "Nothing to do. Tap New task to add one."
        group == Group.Due -> "No due dates. Add one to a task and it shows here, soonest first."
        group is Group.ByTag && group.tagId == StarterTags.TODAY_ID ->
            "Nothing for today. Add #today to a task, or give it today's date, and it shows here and on your widget."
        group is Group.ByTag -> "Nothing in ${tags[group.tagId]?.name ?: "this tag"} yet. New tasks added here get the tag."
        else -> ""
    }
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 32.dp),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedCard(
    task: Task,
    today: LocalDate,
    onOpen: (Task) -> Unit,
    onToggleDone: (Task) -> Unit,
    onLongPress: (Task) -> Unit,
    onToggleCheck: (Task, Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val blocks = remember(task.description) { Markdown.parse(task.description).count { it !is MdBlock.Blank } }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .background(colors.primaryContainer, RoundedCornerShape(24.dp))
            .combinedClickable(onClick = { onOpen(task) }, onLongClick = { onLongPress(task) }, onLongClickLabel = "Task options")
            .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 16.dp)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.PushPin, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("PINNED", style = MaterialTheme.typography.labelMedium, color = colors.primary, modifier = Modifier.weight(1f))
            task.dueDate?.let { DueText(it, today) }
            TaskCheck(done = task.isDone, title = task.title, onToggle = { onToggleDone(task) })
        }
        Text(task.title, style = MaterialTheme.typography.titleLarge, color = colors.onPrimaryContainer, modifier = Modifier.padding(end = 10.dp))
        if (task.description.isNotBlank()) {
            MarkdownView(
                task.description,
                maxBlocks = 6,
                compact = true,
                color = colors.onPrimaryContainer,
                onToggle = { line -> onToggleCheck(task, line) },
                modifier = Modifier.padding(end = 10.dp),
            )
            if (blocks > 6) {
                Text("More…", style = MaterialTheme.typography.labelLarge, color = colors.primary)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskRow(
    task: Task,
    group: Group,
    tags: Map<String, Tag>,
    today: LocalDate,
    onOpen: (Task) -> Unit,
    onToggleDone: (Task) -> Unit,
    onLongPress: (Task) -> Unit,
    onTodayButton: ((Task) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val preview = remember(task.description) { Markdown.preview(task.description) }
    val shownTags = task.tagIds
        .filter { !(group is Group.ByTag && group.tagId == it) }
        .mapNotNull { tags[it] }
        .sortedWith(Grouping.tagOrder)
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .combinedClickable(onClick = { onOpen(task) }, onLongClick = { onLongPress(task) }, onLongClickLabel = "Task options")
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskCheck(done = task.isDone, title = task.title, onToggle = { onToggleDone(task) })
            Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (task.isDone) colors.onSurfaceVariant else colors.onSurface,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (preview.isNotEmpty() && !task.isDone) {
                    Text(preview, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (shownTags.isNotEmpty() && !task.isDone) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 2.dp)) {
                        shownTags.take(3).forEach { tag ->
                            Text(tag.name, style = MaterialTheme.typography.labelMedium, color = tagTone(tag.color).content, maxLines = 1)
                        }
                    }
                }
            }
            if (task.pinned) {
                Icon(Icons.Default.PushPin, contentDescription = "Pinned", tint = colors.primary, modifier = Modifier.padding(start = 8.dp).size(16.dp))
            }
            task.dueDate?.takeIf { !task.isDone }?.let { DueText(it, today, Modifier.padding(start = 8.dp, end = 4.dp)) }
            if (onTodayButton != null && !task.isDone) {
                val inToday = StarterTags.TODAY_ID in task.tagIds
                IconButton(onClick = { onTodayButton(task) }) {
                    Icon(
                        if (inToday) Icons.Filled.Today else Icons.Outlined.OutlinedToday,
                        contentDescription = if (inToday) "Remove ${task.title} from Today" else "Add ${task.title} to Today",
                        tint = if (inToday) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f), modifier = Modifier.padding(start = 48.dp))
    }
}

/**
 * Shown on the first open of a new day: the tasks still open in yesterday's Today, each
 * ticked, to put back in Today with one tap. Untick any to leave them out.
 */
@Composable
private fun BringBackDialog(tasks: List<Task>, onAdd: (Set<String>) -> Unit, onDismiss: () -> Unit) {
    var chosen by remember(tasks) { mutableStateOf(tasks.map { it.id }.toSet()) }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Today, contentDescription = null) },
        title = { Text("Bring these back to Today?") },
        text = {
            Column {
                Text(
                    "Today starts empty each day. These were in Today and aren't done yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(tasks, key = { it.id }) { task ->
                        val on = task.id in chosen
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .toggleable(value = on, role = Role.Checkbox, onValueChange = {
                                    chosen = if (it) chosen + task.id else chosen - task.id
                                }),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = on, onCheckedChange = null)
                            Spacer(Modifier.width(12.dp))
                            Text(task.title, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(chosen) }, enabled = chosen.isNotEmpty()) { Text("Add to Today") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Not now") } },
    )
}

@Composable
private fun TaskMenu(task: Task, onDismiss: () -> Unit, onPin: () -> Unit, onTags: () -> Unit, onDelete: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(task.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column {
                MenuRow(Icons.Default.PushPin, if (task.pinned) "Unpin" else "Pin to top") {
                    onDismiss()
                    onPin()
                }
                MenuRow(Icons.AutoMirrored.Filled.Label, "Tags") {
                    onDismiss()
                    onTags()
                }
                MenuRow(Icons.Default.DeleteOutline, "Delete") {
                    onDismiss()
                    onDelete()
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MenuRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .combinedClickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
