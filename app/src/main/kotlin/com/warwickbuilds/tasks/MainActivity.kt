package com.warwickbuilds.tasks

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.warwickbuilds.tasks.core.Group
import com.warwickbuilds.tasks.lib.DayStart
import com.warwickbuilds.tasks.ui.TasksNavHost
import com.warwickbuilds.tasks.ui.list.GroupRequest
import com.warwickbuilds.tasks.ui.list.QuickAddRequest
import com.warwickbuilds.tasks.ui.theme.TasksTheme

class MainActivity : ComponentActivity() {
    /** Set by the widget: open a task, or open quick add (with the Today tag). */
    private var openTaskId by mutableStateOf<String?>(null)
    private var quickAdd by mutableStateOf<QuickAddRequest?>(null)
    private var openGroup by mutableStateOf<GroupRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handle(intent)
        setContent {
            val wallpaper by tasksApp.settings.wallpaperColours.collectAsStateWithLifecycle()
            TasksTheme(wallpaperColours = wallpaper) {
                TasksNavHost(
                    openTaskId = openTaskId,
                    onOpenTaskHandled = { openTaskId = null },
                    quickAdd = quickAdd,
                    onQuickAddHandled = { quickAdd = null },
                    openGroup = openGroup,
                    onOpenGroupHandled = { openGroup = null },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // A new day empties Today; this is usually where that's first noticed.
        val app = tasksApp
        app.appScope.launch {
            app.dayStart.check()
            DayStart.scheduleNext(app)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent?) {
        when (intent?.action) {
            ACTION_OPEN_TASK -> openTaskId = intent.getStringExtra(EXTRA_TASK_ID)
            ACTION_QUICK_ADD -> quickAdd = QuickAddRequest(intent.getStringExtra(EXTRA_TAG_ID))
            ACTION_OPEN_GROUP -> openGroup = GroupRequest(intent.getStringExtra(EXTRA_GROUP) ?: Group.All.key)
        }
    }

    companion object {
        const val ACTION_OPEN_TASK = "com.warwickbuilds.tasks.OPEN_TASK"
        const val ACTION_QUICK_ADD = "com.warwickbuilds.tasks.QUICK_ADD"
        const val EXTRA_TASK_ID = "task_id"
        const val EXTRA_TAG_ID = "tag_id"
        const val ACTION_OPEN_GROUP = "com.warwickbuilds.tasks.OPEN_GROUP"
        const val EXTRA_GROUP = "group"

        fun openTaskIntent(context: Context, taskId: String): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_OPEN_TASK)
                .setData(android.net.Uri.parse("tasks://task/$taskId"))
                .putExtra(EXTRA_TASK_ID, taskId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)

        fun quickAddIntent(context: Context, tagId: String?): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_QUICK_ADD)
                .putExtra(EXTRA_TAG_ID, tagId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)

        /** Opens the list on one group (the widget opens All). */
        fun openGroupIntent(context: Context, groupKey: String): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_OPEN_GROUP)
                .putExtra(EXTRA_GROUP, groupKey)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)

        fun openAppIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
}
