package com.yy.medtrace.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.yy.medtrace.R
import com.yy.medtrace.navigation.Screen
import com.yy.medtrace.ui.theme.PageHeader
import com.yy.medtrace.ui.theme.PrimaryGradient
import com.yy.medtrace.ui.theme.cardContainerColor
import com.yy.medtrace.ui.theme.computeAge
import com.yy.medtrace.viewmodel.ProfileViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val appVersion = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    var showHelpDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    val defaultMember = uiState.defaultMember

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            PageHeader(
                title = stringResource(R.string.profile_title),
                subtitle = "个人与家庭设置"
            )

            // 渐变档案卡：头像、姓名、关系 + 三项统计
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PrimaryGradient)
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = defaultMember?.name?.firstOrNull()?.toString() ?: "我",
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Column {
                            Text(
                                text = defaultMember?.name ?: stringResource(R.string.profile_default_name),
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = memberSubtitle(defaultMember?.relation, defaultMember?.birthday),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }
                    }
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.24f),
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        GradientStat("${uiState.recordCount}", stringResource(R.string.profile_stat_records))
                        GradientStat("${uiState.memberCount}", stringResource(R.string.profile_stat_members))
                        GradientStat("${uiState.todoCount}", stringResource(R.string.profile_stat_todos))
                    }
                }
            }

            GroupTitle(stringResource(R.string.profile_group_common))
            ListCard {
                MenuRow(
                    icon = Icons.Default.Settings,
                    tint = Color(0xFF0E9F8A),
                    tintBackground = Color(0xFFE6F6F2),
                    title = stringResource(R.string.profile_menu_settings),
                    subtitle = stringResource(R.string.profile_menu_settings_desc),
                    onClick = { navController.navigate(Screen.Settings.route) }
                )
                MenuRow(
                    icon = Icons.AutoMirrored.Filled.Help,
                    tint = Color(0xFF4F68D8),
                    tintBackground = Color(0xFFEBF0FF),
                    title = stringResource(R.string.profile_menu_help),
                    subtitle = stringResource(R.string.profile_menu_help_desc),
                    onClick = { showHelpDialog = true }
                )
                MenuRow(
                    icon = Icons.Default.Feedback,
                    tint = Color(0xFFB97910),
                    tintBackground = Color(0xFFFFF3DF),
                    title = stringResource(R.string.profile_menu_feedback),
                    subtitle = stringResource(R.string.profile_menu_feedback_desc),
                    onClick = {
                        val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                            data = android.net.Uri.parse("mailto:cljkle@163.com")
                            putExtra(
                                android.content.Intent.EXTRA_SUBJECT,
                                context.getString(R.string.profile_email_subject)
                            )
                        }
                        context.startActivity(
                            android.content.Intent.createChooser(
                                intent,
                                context.getString(R.string.profile_chooser_send_email)
                            )
                        )
                    },
                    showDivider = false
                )
            }

            GroupTitle(stringResource(R.string.profile_group_about))
            ListCard {
                MenuRow(
                    icon = Icons.Default.Policy,
                    tint = Color(0xFF5B6B77),
                    tintBackground = Color(0xFFEEF2F5),
                    title = stringResource(R.string.profile_menu_privacy),
                    subtitle = stringResource(R.string.profile_menu_privacy_desc),
                    onClick = { navController.navigate("privacy_policy") }
                )
                MenuRow(
                    icon = Icons.Default.Description,
                    tint = Color(0xFF5B6B77),
                    tintBackground = Color(0xFFEEF2F5),
                    title = stringResource(R.string.profile_menu_terms),
                    subtitle = stringResource(R.string.profile_menu_terms_desc),
                    onClick = { navController.navigate("user_agreement") }
                )
                MenuRow(
                    icon = Icons.Default.Info,
                    tint = Color(0xFF5B6B77),
                    tintBackground = Color(0xFFEEF2F5),
                    title = stringResource(R.string.profile_menu_about),
                    subtitle = "",
                    trailingText = "v$appVersion",
                    onClick = { },
                    showDivider = false
                )
            }

            Spacer(Modifier.height(28.dp))
        }
    }

    if (showHelpDialog) {
        HelpDialog(onDismiss = { showHelpDialog = false })
    }
}

private fun memberSubtitle(relation: String?, birthday: String?): String {
    val rel = relation?.ifBlank { "本人" } ?: "本人"
    val age = birthday?.let { computeAge(it) }
    return if (age != null) "$rel · $age 岁" else rel
}

@Composable
private fun RowScope.GradientStat(count: String, label: String) {
    Column(modifier = Modifier.weight(1f)) {
        Text(
            count,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp),
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 22.dp, bottom = 8.dp)
    )
}

@Composable
private fun ListCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardContainerColor())
    ) {
        content()
    }
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    tint: Color,
    tintBackground: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailingText: String? = null,
    showDivider: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tintBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (trailingText != null) {
                Text(
                    trailingText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.AutoMirrored.Default.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
        if (showDivider) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(start = 60.dp)
            )
        }
    }
}

@Composable
private fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.AutoMirrored.Filled.Help,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                stringResource(R.string.profile_help_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HelpItem(
                    title = stringResource(R.string.profile_help_add_member_title),
                    content = stringResource(R.string.profile_help_add_member_content)
                )
                HelpItem(
                    title = stringResource(R.string.profile_help_add_record_title),
                    content = stringResource(R.string.profile_help_add_record_content)
                )
                HelpItem(
                    title = stringResource(R.string.profile_help_ai_title),
                    content = stringResource(R.string.profile_help_ai_content)
                )
                HelpItem(
                    title = stringResource(R.string.profile_help_backup_title),
                    content = stringResource(R.string.profile_help_backup_content)
                )
                HelpItem(
                    title = stringResource(R.string.profile_help_contact_title),
                    content = stringResource(R.string.profile_help_contact_content)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.profile_btn_got_it), color = MaterialTheme.colorScheme.primary)
            }
        }
    )
}

@Composable
private fun HelpItem(title: String, content: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            content,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
