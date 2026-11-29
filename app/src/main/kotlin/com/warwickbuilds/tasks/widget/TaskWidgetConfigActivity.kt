package com.warwickbuilds.tasks.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.warwickbuilds.tasks.core.Markdown
import com.warwickbuilds.tasks.core.Task
import com.warwickbuilds.tasks.core.TaskWidgetChoice
import com.warwickbuilds.tasks.core.TaskWidgets
import com.warwickbuilds.tasks.tasksApp
import com.warwickbuilds.tasks.ui.theme.TasksTheme
import kotlinx.coroutines.launch

/**
 * Shown when the single-task widget is added (and when it's reconfigured): pick which task
 * it shows. "Pinned task" is first and is the default.
 */
class TaskWidgetConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val appWidgetId = intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        // Backing out without choosing cancels adding the widget.
        setResult(RESULT_CANCELED, resultIntent(appWidgetId))
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val app = tasksApp
        val current = app.settings.taskWidgetChoice(appWidgetId)
        setContent {
            val wallpaper by app.settings.wallpaperColours.collectAsStateWithLifecycle()
            val tasks by app.repository.tasks.collectAsStateWithLifecycle(initialValue = null)
            TasksTheme(wallpaperColours = wallpaper) {
                ChooseTask(
                    current = current,
                    tasks = tasks?.let { TaskWidgets.choices(it) },
                    pinnedTitle = tasks?.firstOrNull { it.pinned && !it.isDone }?.title,
                    onChoose = { choose(appWidgetId, it) },
                    onCancel = { finish() },
                )
            }
        }
    }

    private fun choose(appWidgetId: Int, choice: TaskWidgetChoice) {
        val app = tasksApp
        app.settings.setTaskWidgetChoice(appWidgetId, choice)
        app.appScope.launch {
            val glanceId = runCatching { GlanceAppWidgetManager(app).getGlanceIdBy(appWidgetId) }.getOrNull()
            if (glanceId != null) TaskWidget().update(app, glanceId) else TaskWidget.refresh(app)
        }
        setResult(RESULT_OK, resultIntent(appWidgetId))
        finish()
    }

    private fun resultIntent(appWidgetId: Int) = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChooseTask(
    current: TaskWidgetChoice,
    tasks: List<Task>?,
    pinnedTitle: String?,
    onChoose: (TaskWidgetChoice) -> Unit,
    onCancel: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        topBar = {
            TopAppBar(
                title = { Text("Show on widget") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                navigationIcon = { IconButton(onClick = onCancel) { Icon(Icons.Default.Close, contentDescription = "Cancel") } },
            )
        },
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                ChoiceRow(
                    title = "Pinned task",
                    subtitle = pinnedTitle?.let { "Now: $it" } ?: "Shows whichever task you pin",
                    selected = current == TaskWidgetChoice.Pinned,
                    onClick = { onChoose(TaskWidgetChoice.Pinned) },
                )
                HorizontalDivider(Modifier.padding(horizontal = 20.dp, vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
            }
            items(tasks.orEmpty(), key = { it.id }) { task ->
                ChoiceRow(
                    title = task.title,
                    subtitle = Markdown.preview(task.description, maxLength = 80).ifEmpty { null },
                    selected = current == TaskWidgetChoice.Specific(task.id),
                    onClick = { onChoose(TaskWidgetChoice.Specific(task.id)) },
                )
            }
        }
    }
}

@Composable
private fun ChoiceRow(title: String, subtitle: String?, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
