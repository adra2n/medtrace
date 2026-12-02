package com.yy.medtrace.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.InsertChart
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yy.medtrace.R
import androidx.navigation.NavController
import com.yy.medtrace.data.model.FamilyMember
import com.yy.medtrace.data.model.HealthTodo
import com.yy.medtrace.data.model.MedicalRecord
import com.yy.medtrace.data.settings.UserMode
import com.yy.medtrace.data.settings.UserModeStore
import com.yy.medtrace.ui.components.AddRecordBottomSheet
import com.yy.medtrace.ui.components.EmptyState
import com.yy.medtrace.ui.components.EmptyHomeState
import com.yy.medtrace.ui.theme.SectionTitle
import com.yy.medtrace.ui.theme.AppShapes
import com.yy.medtrace.ui.theme.PrimaryGradient
import com.yy.medtrace.ui.theme.TipCard
import com.yy.medtrace.ui.theme.dashedBorder
import com.yy.medtrace.ui.theme.GradientTopBar
import com.yy.medtrace.ui.state.SelectedMemberHolder
import com.yy.medtrace.ui.theme.SoftElevation
import com.yy.medtrace.ui.theme.cardContainerColor
import com.yy.medtrace.ui.theme.computeAge
import com.yy.medtrace.ui.theme.memberCardColors
import com.yy.medtrace.ui.theme.caption
import com.yy.medtrace.ui.theme.CardPadding
import com.yy.medtrace.ui.theme.CardPaddingElderly
import com.yy.medtrace.ui.theme.SectionGap
import com.yy.medtrace.ui.theme.Info
import com.yy.medtrace.ui.theme.Healthy
import com.yy.medtrace.ui.theme.Reminder
import com.yy.medtrace.ui.theme.NoStatus
import com.yy.medtrace.ui.theme.Urgent
import com.yy.medtrace.ui.components.MemberAvatar
import com.yy.medtrace.ui.components.MemberEditDialog
import com.yy.medtrace.viewmodel.HomeViewModel
import com.yy.medtrace.navigation.Screen
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel(),
    userModeStore: com.yy.medtrace.data.settings.UserModeStore
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddTodoDialog by remember { mutableStateOf(false) }
    var showAddRecordSheet by remember { mutableStateOf(false) }
    var showFabMenu by remember { mutableStateOf(false) }

    val medicationCategory = stringResource(R.string.todo_category_medication)
    var todoInitialCategory by remember { mutableStateOf(medicationCategory) }
    
    val currentMode by userModeStore.currentMode.collectAsState()
    val isElderlyMode = currentMode == UserMode.ELDERLY

    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .padding(horizontal = if (isElderlyMode) CardPaddingElderly else CardPadding),
            verticalArrangement = Arrangement.spacedBy(if (isElderlyMode) 16.dp else 12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // 顶部问候区：日期 + 问候语 + 头像，替代原「医迹」品牌顶栏
            item {
                val defaultMember = uiState.members.firstOrNull { it.id == SelectedMemberHolder.selectedMemberId.value }
                    ?: uiState.members.firstOrNull()
                val greeting = when (LocalTime.now().hour) {
                    in 5..11 -> "早上好"
                    in 12..17 -> "下午好"
                    else -> "晚上好"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.todayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = "$greeting，记录每一份关心",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    // 添加入口：与记录/提醒页的顶部 + 保持一致，避免 FAB 遮挡卡片
                    Box {
                        IconButton(onClick = { showFabMenu = !showFabMenu }) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = stringResource(R.string.screen_home_fab_add),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DropdownMenu(
                            expanded = showFabMenu,
                            onDismissRequest = { showFabMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.screen_home_add_medication)) },
                                onClick = {
                                    showFabMenu = false
                                    todoInitialCategory = medicationCategory
                                    showAddTodoDialog = true
                                },
                                leadingIcon = { Icon(Icons.Filled.Medication, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.screen_home_visit_record)) },
                                onClick = {
                                    showFabMenu = false
                                    showAddRecordSheet = true
                                },
                                leadingIcon = { Icon(Icons.Filled.CameraAlt, contentDescription = null) }
                            )
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { navController.navigate(Screen.Profile.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = defaultMember?.name?.firstOrNull()?.toString() ?: "我",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // 健康概览：把家庭成员数、记录数、待办数收进一张渐变卡，填掉首页上半屏的空洞
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AppShapes.large)
                        .background(PrimaryGradient)
                        .padding(if (isElderlyMode) 20.dp else 18.dp)
                ) {
                    // 柔光装饰
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 44.dp, y = (-56).dp)
                            .size(150.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                    )
                    Column {
                        Text(
                            text = "家庭健康档案",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${uiState.members.size} 位家人 · ${uiState.recentRecords.size} 条就诊记录",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.24f),
                            modifier = Modifier.padding(vertical = 14.dp)
                        )
                        Row(modifier = Modifier.fillMaxWidth()) {
                            HeroStat(count = "${uiState.members.size}", label = "家庭成员")
                            HeroStat(count = "${uiState.recentRecords.size}", label = "就诊记录")
                            HeroStat(count = "${uiState.pendingCount}", label = "待办提醒")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionTitle(
                        text = stringResource(R.string.screen_home_my_family),
                        fontSize = if (isElderlyMode) 20.sp else MaterialTheme.typography.titleMedium.fontSize
                    )
                    if (!isElderlyMode) {
                        TextButton(onClick = { navController.navigate("family") }) {
                            Text(stringResource(R.string.screen_home_family_manage))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                val familyListState = rememberLazyListState()
                LazyRow(
                    state = familyListState,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(uiState.members, key = { it.id }) { member ->
                        val (bg, content) = memberCardColors(member.relation, member.gender)
                        val age = remember(member.birthday) { computeAge(member.birthday) }
                        val selected = member.id == SelectedMemberHolder.selectedMemberId.value
                        Card(
                            modifier = Modifier
                                .width(if (isElderlyMode) 168.dp else 140.dp)
                                .height(if (isElderlyMode) 64.dp else 56.dp)
                                .clickable { navController.navigate("member_detail/${member.id}") },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = cardContainerColor()),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                MemberAvatar(
                                    member = member,
                                    modifier = Modifier.size(if (isElderlyMode) 40.dp else 32.dp),
                                    fallbackBackground = content.copy(alpha = 0.18f),
                                    fallbackContent = content
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        member.name,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontSize = if (isElderlyMode) 18.sp else 13.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        stringResource(R.string.screen_home_member_info, member.relation, age ?: 0),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = if (isElderlyMode) 14.sp else 11.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (!isElderlyMode) {
                        item {
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .dashedBorder(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                        1.dp,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { navController.navigate("family") },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.screen_home_family_manage),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionTitle(
                        text = stringResource(R.string.screen_home_recent_reminders, uiState.pendingCount),
                        fontSize = if (isElderlyMode) 20.sp else MaterialTheme.typography.titleMedium.fontSize
                    )
                    if (!isElderlyMode) {
                        TextButton(onClick = { navController.navigate(Screen.Reminders.route) }) {
                            Text("查看全部 ›")
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (uiState.todos.isEmpty()) {
                    // 内嵌空状态行：不再占一整张卡，只提示下一步
                    val shape = RoundedCornerShape(14.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(cardContainerColor())
                            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "今日暂无待办提醒",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.clickable { showAddTodoDialog = true }
                        ) {
                            Text(
                                text = "+ 添加",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapes.large,
                        colors = CardDefaults.cardColors(containerColor = cardContainerColor()),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = SoftElevation)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val memberMap = remember(uiState.members) {
                                uiState.members.associateBy { it.id }
                            }
                            uiState.todos.take(5).forEachIndexed { idx, todo ->
                                if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                val todoMember = memberMap[todo.memberId]
                                RecentReminderItem(
                                    todo = todo,
                                    member = todoMember,
                                    onToggle = { viewModel.toggleTodoDone(todo.id, !todo.done) },
                                    isElderlyMode = isElderlyMode
                                )
                            }
                            if (uiState.todos.size > 5) {
                                Text(
                                    stringResource(R.string.screen_home_view_all, uiState.pendingCount),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = if (isElderlyMode) 16.sp else MaterialTheme.typography.labelMedium.fontSize
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { navController.navigate(Screen.Reminders.route) }
                                        .padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (!isElderlyMode && uiState.recentRecords.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            SectionTitle(stringResource(R.string.screen_home_recent_records))
                            Text(
                                text = stringResource(R.string.screen_home_recent_records_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = {
                            navController.navigate("medical_records") {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }) {
                            Text(stringResource(R.string.screen_home_view_all_records))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // 每位家人最近一次就诊，点击进入就诊详情
                        uiState.recentRecords.forEach { record ->
                            val member = uiState.members.find { it.id == record.patientId }
                            val timeAgo = rememberTimeAgo(record.onsetTime)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { navController.navigate("record_detail/${record.id}") },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = cardContainerColor()),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (member != null) {
                                            val (bg, content) = memberCardColors(member.relation, member.gender)
                                            MemberAvatar(
                                                member = member,
                                                size = 36.dp,
                                                fallbackBackground = content.copy(alpha = 0.18f),
                                                fallbackContent = content
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = member?.name ?: record.patientName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = record.diagnosis,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = timeAgo,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.LocalHospital,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = record.hospital.ifBlank { "未填写医院" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (record.medItems.isNotEmpty()) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "${record.medItems.size} 种药品",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isElderlyMode) {
                item {
                    TipCard(
                        title = "记录小提示",
                        text = "就诊后 24 小时内补录，用药与复查信息更完整，提醒也会自动生成。"
                    )
                }
            }

        }
    }

    // 添加待办对话框
    if (showAddTodoDialog) {
        AddTodoDialog(
            members = uiState.members,
            initialCategory = todoInitialCategory,
            onDismiss = { showAddTodoDialog = false },
            onSave = { memberId, memberName, content, dueDate, repeatType, category, reminderTime ->
                viewModel.addTodo(
                    memberId = memberId,
                    memberName = memberName,
                    content = content,
                    dueDate = dueDate,
                    repeatType = repeatType,
                    category = category,
                    reminderTime = reminderTime
                )
                showAddTodoDialog = false
            }
        )
    }

    // 添加就诊记录 BottomSheet
    if (showAddRecordSheet) {
        AddRecordBottomSheet(
            onDismiss = { showAddRecordSheet = false },
            onNext = { memberId, visitType, diagnosis, hospital, onsetTime ->
                showAddRecordSheet = false
                navController.navigate("add_record/-1?memberId=$memberId&diagnosis=$diagnosis&hospital=$hospital&onsetTime=$onsetTime&visitType=$visitType")
            },
            members = uiState.members
        )
    }
}




@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddTodoDialog(
    members: List<FamilyMember>,
    initialCategory: String = stringResource(R.string.todo_category_other),
    onDismiss: () -> Unit,
    onSave: (memberId: Long, memberName: String, content: String, dueDate: LocalDate, repeatType: String, category: String, reminderTime: String) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(initialCategory) }
    var selectedMemberId by remember { mutableStateOf<Long?>(members.firstOrNull()?.id) }
    val selectedMember = members.firstOrNull { it.id == selectedMemberId }
    var memberExpanded by remember { mutableStateOf(false) }
    var dueDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var repeatType by remember { mutableStateOf("none") }
    var showRepeatDialog by remember { mutableStateOf(false) }
    var reminderTime by remember { mutableStateOf("09:00") }
    var showTimePicker by remember { mutableStateOf(false) }

    val categories = listOf(stringResource(R.string.todo_category_medication) to "💊", stringResource(R.string.todo_category_followup) to "🏥", stringResource(R.string.todo_category_checkup) to "🔬", stringResource(R.string.todo_category_other) to "📋")

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            dueDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) { Text(stringResource(R.string.screen_home_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.screen_home_cancel)) }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showRepeatDialog) {
        RepeatPickerDialog(
            currentType = repeatType,
            onConfirm = { type ->
                repeatType = type
                showRepeatDialog = false
            },
            onDismiss = { showRepeatDialog = false }
        )
    }

    if (showTimePicker) {
        val parts = reminderTime.split(":")
        val initialHour = parts.getOrNull(0)?.toIntOrNull() ?: 9
        val initialMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        
        val timePickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = true
        )
        
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.screen_home_select_reminder_time)) },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val hour = timePickerState.hour.toString().padStart(2, '0')
                        val minute = timePickerState.minute.toString().padStart(2, '0')
                        reminderTime = "$hour:$minute"
                        showTimePicker = false
                    }
                ) { Text(stringResource(R.string.screen_home_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(stringResource(R.string.screen_home_cancel)) }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.screen_home_add_todo),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text(stringResource(R.string.screen_home_todo_content)) },
                placeholder = { Text(stringResource(R.string.screen_home_todo_content_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            // 提醒类别
            Text(stringResource(R.string.screen_home_reminder_category), style = MaterialTheme.typography.labelMedium)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // 第一行：用药、复查
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    categories.take(2).forEach { (type, icon) ->
                        FilterChip(
                            selected = category == type,
                            onClick = { category = type },
                            label = { Text("$icon$type") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                // 第二行：检查、其他
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    categories.drop(2).forEach { (type, icon) ->
                        FilterChip(
                            selected = category == type,
                            onClick = { category = type },
                            label = { Text("$icon$type") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            ExposedDropdownMenuBox(
                expanded = memberExpanded,
                onExpandedChange = { memberExpanded = !memberExpanded }
            ) {
                OutlinedTextField(
                    value = selectedMember?.let { stringResource(R.string.screen_home_member_format, it.name, it.relation.ifBlank { stringResource(R.string.screen_home_member_default) }) } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    label = { Text(stringResource(R.string.screen_home_related_member)) },
                    trailingIcon = { Icon(Icons.Filled.ArrowDropDown, stringResource(R.string.screen_home_select_member), tint = MaterialTheme.colorScheme.primary) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.primary,
                        disabledBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                DropdownMenu(
                    expanded = memberExpanded,
                    onDismissRequest = { memberExpanded = false },
                    modifier = Modifier.exposedDropdownSize()
                ) {
                    members.forEach { m ->
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.screen_home_member_format, m.name, m.relation.ifBlank { stringResource(R.string.screen_home_member_default) })) },
                            onClick = { selectedMemberId = m.id; memberExpanded = false }
                        )
                    }
                }
            }
            val dateLabel = if (dueDate == LocalDate.now()) stringResource(R.string.screen_home_today_label) else dueDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            OutlinedTextField(
                value = dateLabel,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.screen_home_planned_date)) },
                trailingIcon = { Icon(Icons.Filled.DateRange, stringResource(R.string.screen_home_select_date), tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.primary,
                    disabledBorderColor = MaterialTheme.colorScheme.outline
                ),
                enabled = false
            )
            val repeatLabel = when (repeatType) {
                "day" -> stringResource(R.string.screen_home_repeat_day)
                "week" -> stringResource(R.string.screen_home_repeat_week)
                "month" -> stringResource(R.string.screen_home_repeat_month)
                "year" -> stringResource(R.string.screen_home_repeat_year)
                else -> stringResource(R.string.screen_home_no_repeat)
            }
            OutlinedTextField(
                value = repeatLabel,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.screen_home_repeat)) },
                trailingIcon = { Icon(Icons.Filled.ArrowDropDown, stringResource(R.string.screen_home_select_repeat), tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.fillMaxWidth().clickable { showRepeatDialog = true },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.primary,
                    disabledBorderColor = MaterialTheme.colorScheme.outline
                ),
                enabled = false
            )
            OutlinedTextField(
                value = reminderTime,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.screen_home_reminder_time)) },
                trailingIcon = { Icon(Icons.Filled.DateRange, stringResource(R.string.screen_home_select_time), tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.fillMaxWidth().clickable { showTimePicker = true },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.primary,
                    disabledBorderColor = MaterialTheme.colorScheme.outline
                ),
                enabled = false
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.screen_home_cancel)) }
                Button(
                    onClick = {
                        val m = selectedMember ?: return@Button
                        onSave(m.id, m.name, content.trim(), dueDate, repeatType, category, reminderTime)
                    },
                    modifier = Modifier.weight(1f),
                    enabled = content.isNotBlank() && selectedMemberId != null
                ) { Text(stringResource(R.string.screen_home_save)) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RepeatPickerDialog(
    currentType: String,
    onConfirm: (type: String) -> Unit,
    onDismiss: () -> Unit
) {
    var repeatEnabled by remember { mutableStateOf(currentType != "none") }
    var selectedType by remember { mutableStateOf(if (currentType == "none") "day" else currentType) }

    val units = listOf("day" to stringResource(R.string.screen_home_unit_day), "week" to stringResource(R.string.screen_home_unit_week))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.screen_home_set_repeat)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = !repeatEnabled,
                        onClick = { repeatEnabled = false },
                        label = { Text(stringResource(R.string.screen_home_no_repeat)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = repeatEnabled,
                        onClick = { repeatEnabled = true },
                        label = { Text(stringResource(R.string.screen_home_repeat_enabled)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (repeatEnabled) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        units.forEach { (type, label) ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val type = if (repeatEnabled) selectedType else "none"
                onConfirm(type)
            }) { Text(stringResource(R.string.screen_home_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.screen_home_cancel)) }
        }
    )
}

@Composable
private fun RowScope.HeroStat(count: String, label: String) {
    Column(modifier = Modifier.weight(1f)) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f)
        )
    }
}
