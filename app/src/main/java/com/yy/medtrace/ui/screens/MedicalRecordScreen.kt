package com.yy.medtrace.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.yy.medtrace.R
import com.yy.medtrace.data.model.FamilyMember
import com.yy.medtrace.data.model.MedicalRecord
import com.yy.medtrace.data.settings.UserMode
import com.yy.medtrace.ui.components.AddRecordBottomSheet
import com.yy.medtrace.ui.components.EmptyState
import com.yy.medtrace.ui.theme.PageHeader
import com.yy.medtrace.ui.theme.TipCard
import com.yy.medtrace.ui.theme.cardContainerColor
import com.yy.medtrace.ui.theme.computeAge
import com.yy.medtrace.ui.theme.memberCardColors
import com.yy.medtrace.ui.components.MemberAvatar
import com.yy.medtrace.viewmodel.MedicalRecordViewModel
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalRecordScreen(
    viewModel: MedicalRecordViewModel = hiltViewModel(),
    navController: NavController,
    userModeStore: com.yy.medtrace.data.settings.UserModeStore
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddRecordSheet by remember { mutableStateOf(false) }
    var filterMemberId by remember { mutableStateOf<Long?>(null) }

    val currentMode by userModeStore.currentMode.collectAsState()
    val isElderlyMode = currentMode == UserMode.ELDERLY

    // 就诊只记录到日期，不展示时分
    val dateFormatter = remember { DateTimeFormatter.ofPattern("yyyy 年 M 月 d 日") }

    // 「记录」页展示所有人的记录：memberId = null 走全量查询（不按成员过滤）。
    LaunchedEffect(Unit) {
        viewModel.loadMembers()
        viewModel.loadRecords(memberId = null)
    }

    val sortedRecords = remember(uiState.records) {
        uiState.records.sortedByDescending { it.onsetTime }
    }
    val filteredRecords = remember(sortedRecords, filterMemberId) {
        val id = filterMemberId
        if (id == null) sortedRecords else sortedRecords.filter { it.patientId == id }
    }

    Scaffold { padding ->
        val listState = rememberLazyListState()
        val isRefreshing by viewModel.isRefreshing.collectAsState()

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(
                    start = if (isElderlyMode) 20.dp else 16.dp,
                    end = if (isElderlyMode) 20.dp else 16.dp,
                    bottom = 24.dp
                )
            ) {
                item(key = "header") {
                    PageHeader(
                        title = stringResource(R.string.medical_record_title),
                        subtitle = if (uiState.records.isEmpty()) {
                            stringResource(R.string.medical_record_subtitle_count, 0)
                        } else {
                            "共 ${uiState.records.size} 条记录 · 按时间倒序"
                        },
                        titleStyle = MaterialTheme.typography.titleLarge,
                        action = {
                            IconButton(onClick = { showAddRecordSheet = true }) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = stringResource(R.string.medical_record_cd_add),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    )
                }

                if (uiState.members.isNotEmpty() && !isElderlyMode) {
                    item(key = "filters") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 6.dp)
                        ) {
                            item {
                                MemberFilterChip(
                                    label = "全部 ${uiState.records.size}",
                                    selected = filterMemberId == null,
                                    onClick = { filterMemberId = null }
                                )
                            }
                            items(uiState.members, key = { "chip_${it.id}" }) { member ->
                                MemberFilterChip(
                                    label = member.name,
                                    selected = filterMemberId == member.id,
                                    onClick = { filterMemberId = member.id }
                                )
                            }
                        }
                    }
                }

                when {
                    uiState.isLoading -> item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator() }
                    }

                    uiState.error != null -> item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                stringResource(
                                    R.string.medical_record_error_loading,
                                    uiState.error ?: ""
                                ),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    filteredRecords.isEmpty() -> item {
                        EmptyState(
                            icon = Icons.Default.MedicalServices,
                            title = stringResource(R.string.medical_record_empty_no_records_all),
                            hint = stringResource(R.string.medical_record_empty_hint),
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }

                    else -> {
                        items(filteredRecords, key = { it.id }) { record ->
                            TimelineRecordItem(
                                record = record,
                                member = uiState.members.find { it.id == record.patientId },
                                dateFormatter = dateFormatter,
                                onClick = { navController.navigate("record_detail/${record.id}") }
                            )
                        }

                        item(key = "end") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.isLoadingMore) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                } else if (!uiState.hasMore) {
                                    Text(
                                        "— 已加载全部 ${uiState.records.size} 条记录 —",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        item(key = "tip") {
                            if (!isElderlyMode) {
                                TipCard(
                                    title = "把每次就诊串成时间线",
                                    text = "同类症状的就诊记录会自动聚合，方便复盘病情变化。"
                                )
                            }
                        }
                    }
                }
            }
        }

        // 滚动到底部附近时加载下一页
        val shouldLoadMore by remember {
            derivedStateOf {
                val lastVisibleItem =
                    listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                val totalItems = listState.layoutInfo.totalItemsCount
                lastVisibleItem >= totalItems - 3 &&
                    !uiState.isLoadingMore &&
                    !uiState.isLoading &&
                    uiState.hasMore
            }
        }

        LaunchedEffect(shouldLoadMore) {
            if (shouldLoadMore) viewModel.loadMore()
        }
    }

    if (showAddRecordSheet) {
        AddRecordBottomSheet(
            onDismiss = { showAddRecordSheet = false },
            onNext = { memberId, visitType, diagnosis, hospital, onsetTime ->
                showAddRecordSheet = false
                navController.navigate(
                    "add_record/-1?memberId=$memberId&diagnosis=$diagnosis" +
                        "&hospital=$hospital&onsetTime=$onsetTime&visitType=$visitType"
                )
            },
            members = uiState.members
        )
    }
}

@Composable
private fun MemberFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else cardContainerColor(),
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
        )
    }
}

/**
 * 时间线记录卡：左侧竖轴 + 日期标签 + 内容卡，替代原来的折叠列表卡。
 */
@Composable
private fun TimelineRecordItem(
    record: MedicalRecord,
    member: FamilyMember?,
    dateFormatter: DateTimeFormatter,
    onClick: () -> Unit
) {
    val timeAgo = rememberTimeAgo(record.onsetTime)
    val railColor = Color(0xFFDDE8E6)

    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
        // 竖轴 + 节点圆点
        Box(
            modifier = Modifier
                .width(20.dp)
                .fillMaxHeight()
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 14.dp)
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(railColor)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 30.dp, start = 1.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }

        Column(modifier = Modifier.padding(bottom = 14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = record.onsetTime.format(dateFormatter),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardContainerColor()),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = record.diagnosis.ifBlank { "未填写诊断" },
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = memberSummary(member, record.patientName),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(10.dp))
                    // 医院名独占一行，最多两行完整显示；药品 chip 与时间放到下一行
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            Icons.Default.LocalHospital,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp).padding(top = 2.dp)
                        )
                        Text(
                            text = record.hospital.ifBlank { "未填写医院" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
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
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = timeAgo,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/** "高奕扬 · 儿子 11 岁"；成员已删除时退回记录里存的姓名。 */
private fun memberSummary(member: FamilyMember?, patientName: String): String {
    if (member == null) return patientName
    val age = computeAge(member.birthday)
    val relation = member.relation.ifBlank { "家人" }
    return if (age != null) "${member.name} · $relation $age 岁" else "${member.name} · $relation"
}
