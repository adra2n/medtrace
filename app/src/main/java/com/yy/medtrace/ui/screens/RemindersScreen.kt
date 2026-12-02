package com.yy.medtrace.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yy.medtrace.R
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.yy.medtrace.data.model.HealthTodo
import com.yy.medtrace.data.settings.UserMode
import com.yy.medtrace.ui.components.RepeatType
import com.yy.medtrace.ui.components.SectionHeader
import com.yy.medtrace.ui.components.TodoCategory
import com.yy.medtrace.ui.components.TodoEditSheet
import com.yy.medtrace.ui.components.repeatLabelOrNull
import com.yy.medtrace.ui.components.todoCategoryLabel
import com.yy.medtrace.ui.theme.AppShapes
import com.yy.medtrace.ui.theme.CardPadding
import com.yy.medtrace.ui.theme.CardPaddingElderly
import com.yy.medtrace.ui.theme.PageHeader
import com.yy.medtrace.ui.theme.cardContainerColor
import com.yy.medtrace.viewmodel.RemindersViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    viewModel: RemindersViewModel = hiltViewModel(),
    navController: NavController,
    userModeStore: com.yy.medtrace.data.settings.UserModeStore
) {
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    var showTodoSheet by remember { mutableStateOf(false) }
    var editingTodo by remember { mutableStateOf<HealthTodo?>(null) }
    var sheetCategory by remember { mutableStateOf(TodoCategory.OTHER) }

    val currentMode by userModeStore.currentMode.collectAsState()
    val isElderlyMode = currentMode == UserMode.ELDERLY

    LaunchedEffect(Unit) {
        viewModel.loadReminders()
    }

    val members = uiState.members
    val todos = uiState.todos

    fun openSheet(category: TodoCategory) {
        editingTodo = null
        sheetCategory = category
        showTodoSheet = true
    }

    Scaffold { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = if (isElderlyMode) 24.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (isElderlyMode) CardPaddingElderly else CardPadding),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item(key = "header") {
                    PageHeader(
                        title = stringResource(R.string.screen_reminders_title),
                        subtitle = stringResource(R.string.screen_reminders_subtitle),
                        titleStyle = MaterialTheme.typography.titleLarge,
                        action = {
                            IconButton(onClick = { openSheet(TodoCategory.MEDICATION) }) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = stringResource(R.string.screen_reminders_add_reminder),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    )
                }

                // 快速添加 - 长辈版隐藏
                if (!isElderlyMode) {
                    item(key = "quick_add") {
                        QuickAddSection(onAdd = { openSheet(it) })
                    }
                }

                if (todos.isEmpty()) {
                    item(key = "empty") {
                        EmptyReminders(onAdd = { openSheet(TodoCategory.MEDICATION) })
                    }
                    item(key = "week_note") {
                        WeekNote()
                    }
                } else {
                    item(key = "header_all_reminders") {
                        SectionHeader(
                            icon = Icons.Default.Notifications,
                            title = stringResource(R.string.screen_reminders_all_title),
                            count = todos.size
                        )
                    }
                    items(todos, key = { "todo_${it.id}" }) { todo ->
                        ReminderItem(
                            todo = todo,
                            onToggle = { viewModel.setTodoDone(todo.id, !todo.done) },
                            onDelete = { viewModel.deleteTodo(todo) },
                            onEdit = { editingTodo = todo },
                            isElderlyMode = isElderlyMode
                        )
                    }
                }
            }
        }
    }

    if (showTodoSheet) {
        TodoEditSheet(
            members = members,
            initialCategory = sheetCategory,
            isElderlyMode = isElderlyMode,
            onDismiss = { showTodoSheet = false },
            onSave = { memberId, memberName, content, dueDate, repeatType, category, reminderTime ->
                viewModel.insertTodo(
                    HealthTodo(
                        memberId = memberId,
                        memberName = memberName,
                        content = content,
                        dueDate = dueDate,
                        repeatType = repeatType.storageKey,
                        category = category,
                        reminderTime = reminderTime
                    )
                )
                showTodoSheet = false
            }
        )
    }

    editingTodo?.let { todo ->
        TodoEditSheet(
            members = members,
            todo = todo,
            isElderlyMode = isElderlyMode,
            onDismiss = { editingTodo = null },
            onSave = { _, _, content, dueDate, repeatType, category, reminderTime ->
                viewModel.updateTodo(
                    todo.copy(
                        content = content,
                        category = category,
                        dueDate = dueDate,
                        repeatType = repeatType.storageKey,
                        reminderTime = reminderTime
                    )
                )
                editingTodo = null
            }
        )
    }
}

/** 空状态压缩为引导卡：图标 + 一句话 + 主按钮。 */
@Composable
private fun EmptyReminders(onAdd: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cardContainerColor())
            .padding(horizontal = 18.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFE6F6F2), Color(0xFFEEF2FF)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Notifications,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.screen_reminders_empty_title),
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "添加用药、复查或检查提醒，到点会及时通知你和家人",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onAdd) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("添加第一个提醒")
        }
    }
}

@Composable
private fun WeekNote() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF0F5FA))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Icon(
            Icons.Default.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "本周暂无安排。用药提醒默认在当天 08:00 推送，可在设置中调整。",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun ReminderItem(
    todo: HealthTodo,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    isElderlyMode: Boolean = false
) {
    val isOverdue = todo.dueDate.isBefore(LocalDate.now()) && !todo.done
    val repeatLabel = repeatLabelOrNull(RepeatType.fromKey(todo.repeatType))
    var showActions by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { showActions = !showActions }
            .padding(vertical = if (isElderlyMode) 8.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = todo.done,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.size(if (isElderlyMode) 32.dp else 24.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                todo.content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = if (isElderlyMode) 18.sp
                    else MaterialTheme.typography.bodyMedium.fontSize
                ),
                color = if (todo.done) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (todo.done) TextDecoration.LineThrough else null
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    modifier = Modifier.size(if (isElderlyMode) 16.dp else 12.dp),
                    tint = if (isOverdue) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    todo.dueDate.format(DateTimeFormatter.ofPattern("MM-dd")),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (isElderlyMode) 14.sp
                        else MaterialTheme.typography.labelSmall.fontSize
                    ),
                    color = if (isOverdue) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (repeatLabel != null) {
                    Surface(
                        shape = AppShapes.extraSmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            repeatLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (isElderlyMode) 14.sp
                                else MaterialTheme.typography.labelSmall.fontSize
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    todo.memberName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (isElderlyMode) 14.sp
                        else MaterialTheme.typography.labelSmall.fontSize
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (showActions) {
            IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = stringResource(R.string.screen_reminders_edit),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.screen_reminders_delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            IconButton(onClick = { showActions = true }, modifier = Modifier.size(48.dp)) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.cd_more_actions),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/** 四宫格快速入口：高度比原来的整张卡片少约 40%。 */
@Composable
private fun QuickAddSection(onAdd: (TodoCategory) -> Unit) {
    val tints = listOf(
        Color(0xFF0E9F8A) to Color(0xFFE6F6F2), // 用药
        Color(0xFF4F68D8) to Color(0xFFEBF0FF), // 复查
        Color(0xFFB97910) to Color(0xFFFFF3DF), // 检查
        Color(0xFF5B6B77) to Color(0xFFEEF2F5)  // 其他
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(cardContainerColor())
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = stringResource(R.string.screen_reminders_quick_add),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(13.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TodoCategory.entries.forEachIndexed { index, category ->
                val (tint, bg) = tints[index % tints.size]
                QuickAddItem(
                    icon = category.icon,
                    label = todoCategoryLabel(category),
                    tint = tint,
                    background = bg,
                    onClick = { onAdd(category) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickAddItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(background),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(17.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
