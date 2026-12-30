package com.warwickbuilds.tasks.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.itemsIndexed
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontFamily
import androidx.glance.text.FontStyle
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.warwickbuilds.tasks.MainActivity
import com.warwickbuilds.tasks.core.Markdown
import com.warwickbuilds.tasks.core.MdBlock
import com.warwickbuilds.tasks.core.MdSpan
import com.warwickbuilds.tasks.core.Task
import com.warwickbuilds.tasks.core.TaskWidgetContent
import com.warwickbuilds.tasks.core.TaskWidgets
import com.warwickbuilds.tasks.core.plainText
import com.warwickbuilds.tasks.tasksApp

/**
 * The single-task widget: one task's title and its full description, drawn from Markdown.
 * Each widget shows the task picked when it was added (the pinned task by default).
 * Tap to open the task, tick checklist items right on the widget.
 */
class TaskWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.tasksApp
        val repo = app.repository
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val initial = repo.allTasks()
        val wallpaper = app.settings.wallpaperColours.value && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        provideContent {
            val tasks by repo.tasks.collectAsState(initial = initial)
            // Read again whenever a widget's choice changes, so reconfiguring redraws straight away.
            val changes by app.settings.taskWidgetChanges.collectAsState()
            val choice = changes.let { app.settings.taskWidgetChoice(appWidgetId) }
            val content = TaskWidgets.resolve(tasks, choice)
            if (wallpaper) {
                GlanceTheme { Content(context, appWidgetId, content) }
            } else {
                GlanceTheme(colors = CalmWidgetColors) { Content(context, appWidgetId, content) }
            }
        }
    }

    companion object {
        suspend fun refresh(context: Context) {
            Widgets.update(context, TaskWidgetReceiver::class.java, TaskWidget())
        }

        /** Opens the "choose a task" screen for widget [appWidgetId]. */
        fun configureIntent(context: Context, appWidgetId: Int): Intent =
            Intent(context, TaskWidgetConfigActivity::class.java)
                .setAction(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                .setData(Uri.parse("tasks://widget/$appWidgetId"))
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}

@Composable
private fun Content(context: Context, appWidgetId: Int, content: TaskWidgetContent) {
    Column(
        GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.widgetBackground)
            .cornerRadius(28.dp)
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
    ) {
        when (content) {
            is TaskWidgetContent.Show -> TaskBody(context, content.task)
            TaskWidgetContent.NothingPinned -> Message(context, appWidgetId, "Nothing is pinned. Pin a task in the app, or tap to pick one.")
            TaskWidgetContent.Missing -> Message(context, appWidgetId, "This task was deleted. Tap to pick another.")
        }
    }
}

@Composable
private fun Message(context: Context, appWidgetId: Int, text: String) {
    Text(
        text,
        style = TextStyle(fontSize = 14.sp, color = GlanceTheme.colors.onSurfaceVariant),
        modifier = GlanceModifier
            .fillMaxSize()
            .clickable(actionStartActivity(TaskWidget.configureIntent(context, appWidgetId))),
    )
}

@Composable
private fun TaskBody(context: Context, task: Task) {
    val open = actionStartActivity(MainActivity.openTaskIntent(context, task.id))
    Text(
        task.title,
        maxLines = 3,
        style = TextStyle(
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = if (task.isDone) GlanceTheme.colors.onSurfaceVariant else GlanceTheme.colors.onSurface,
            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
        ),
        modifier = GlanceModifier.fillMaxWidth().clickable(open),
    )
    Spacer(GlanceModifier.height(6.dp))
    val blocks = Markdown.parse(task.description)
    if (blocks.isEmpty()) {
        Text(
            "No description.",
            style = TextStyle(fontSize = 14.sp, color = GlanceTheme.colors.onSurfaceVariant),
            modifier = GlanceModifier.fillMaxSize().clickable(open),
        )
        return
    }
    LazyColumn(GlanceModifier.fillMaxSize()) {
        itemsIndexed(blocks, itemId = { i, _ -> i.toLong() }) { _, block ->
            Block(task, block, open)
        }
    }
}

@Composable
private fun Block(task: Task, block: MdBlock, open: Action) {
    val body = GlanceTheme.colors.onSurface
    when (block) {
        is MdBlock.Heading -> Text(
            block.spans.plainText(),
            style = TextStyle(fontSize = if (block.level <= 1) 17.sp else if (block.level == 2) 16.sp else 15.sp, fontWeight = FontWeight.Bold, color = body),
            modifier = GlanceModifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp).clickable(open),
        )
        is MdBlock.Paragraph -> Text(
            block.spans.plainText(),
            style = spansStyle(block.spans, body),
            modifier = GlanceModifier.fillMaxWidth().padding(vertical = 3.dp).clickable(open),
        )
        is MdBlock.Quote -> Text(
            block.spans.plainText(),
            style = TextStyle(fontSize = 14.sp, fontStyle = FontStyle.Italic, color = GlanceTheme.colors.onSurfaceVariant),
            modifier = GlanceModifier.fillMaxWidth().padding(start = 10.dp, top = 3.dp, bottom = 3.dp).clickable(open),
        )
        is MdBlock.Code -> Box(GlanceModifier.fillMaxWidth().padding(vertical = 3.dp)) {
            Text(
                block.text,
                style = TextStyle(fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = body),
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(GlanceTheme.colors.surfaceVariant)
                    .cornerRadius(8.dp)
                    .padding(8.dp)
                    .clickable(open),
            )
        }
        MdBlock.Rule -> Box(GlanceModifier.fillMaxWidth().padding(vertical = 6.dp)) {
            Box(GlanceModifier.fillMaxWidth().height(1.dp).background(GlanceTheme.colors.outline)) {}
        }
        is MdBlock.Blank -> Spacer(GlanceModifier.height((block.lines * 16).dp))
        is MdBlock.Item -> Item(task, block, open)
    }
}

@Composable
private fun Item(task: Task, item: MdBlock.Item, open: Action) {
    val text = item.spans.plainText()
    Row(
        GlanceModifier.fillMaxWidth().padding(start = (item.depth * 16).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (val marker = item.marker) {
            is MdBlock.Marker.Check -> {
                CheckBox(
                    checked = marker.checked,
                    onCheckedChange = actionRunCallback<ToggleCheckAction>(
                        actionParametersOf(ToggleCheckAction.TaskId to task.id, ToggleCheckAction.Line to item.line),
                    ),
                    modifier = GlanceModifier.semantics { contentDescription = text },
                )
                Text(
                    text,
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = if (marker.checked) GlanceTheme.colors.onSurfaceVariant else GlanceTheme.colors.onSurface,
                        textDecoration = if (marker.checked) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    modifier = GlanceModifier.defaultWeight().clickable(open),
                )
            }
            else -> {
                val bullet = if (marker is MdBlock.Marker.Number) "${marker.n}." else "•"
                Text(bullet, style = TextStyle(fontSize = 14.sp, color = GlanceTheme.colors.primary), modifier = GlanceModifier.width(20.dp))
                Text(
                    text,
                    style = spansStyle(item.spans, GlanceTheme.colors.onSurface),
                    modifier = GlanceModifier.defaultWeight().padding(vertical = 3.dp).clickable(open),
                )
            }
        }
    }
}

/** A widget line takes one style, so bold/italic/strike apply only when the whole line has it. */
private fun spansStyle(spans: List<MdSpan>, color: ColorProvider): TextStyle {
    val styled = spans.filter { it.text.isNotBlank() }
    val all = { test: (MdSpan) -> Boolean -> styled.isNotEmpty() && styled.all(test) }
    return TextStyle(
        fontSize = 14.sp,
        color = color,
        fontWeight = if (all { it.bold }) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (all { it.italic }) FontStyle.Italic else FontStyle.Normal,
        textDecoration = if (all { it.strike }) TextDecoration.LineThrough else TextDecoration.None,
        fontFamily = if (all { it.code }) FontFamily.Monospace else null,
    )
}

/** Ticks or unticks a checklist item from the widget. */
class ToggleCheckAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[TaskId] ?: return
        val line = parameters[Line] ?: return
        context.tasksApp.repository.toggleCheck(id, line)
    }

    companion object {
        val TaskId = ActionParameters.Key<String>("task_id")
        val Line = ActionParameters.Key<Int>("line")
    }
}

class TaskWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TaskWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach { context.tasksApp.settings.forgetTaskWidget(it) }
    }
}
