package com.yy.medtrace.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

// 卡片形状：比旧版收敛一档，配合发丝边框更干净
val CardShape = RoundedCornerShape(18.dp)

// 卡片阴影：从 8dp 降到 2dp，避免多张卡片投影叠加显脏
val SoftElevation = 2.dp

/**
 * 全应用统一的卡片阴影。
 *
 * 之前各屏幕直接写 `CardDefaults.cardElevation(defaultElevation = SoftElevation)`，
 * 一旦需要调整就会出现漂移；统一从这里取，保证所有卡片投影一致。
 */
@Composable
fun appCardElevation(): CardElevation = CardDefaults.cardElevation(
    defaultElevation = SoftElevation,
    pressedElevation = SoftElevation,
    focusedElevation = SoftElevation,
    hoveredElevation = SoftElevation,
    draggedElevation = SoftElevation
)

/** 135° 青绿 → 薄荷 → 靛蓝渐变，用于概览卡与个人档案卡。 */
val PrimaryGradient: Brush
    get() = Brush.linearGradient(
        colors = listOf(PrimaryVivid, PrimaryGradientEnd, AccentBlue)
    )

// 全局间距常量
val ScreenHorizontalPadding = 16.dp
val ScreenHorizontalPaddingElderly = 20.dp
val CardPadding = 16.dp
val CardPaddingElderly = 20.dp
val SectionGap = 12.dp

@Composable
fun GradientTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: @Composable (() -> Unit)? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            navigationIcon?.let {
                it()
            }
            leadingContent?.let {
                it()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                subtitle?.let {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = actions
            )
        }
    }
}

/**
 * 页面头部：大标题 + 副标题 + 右侧操作。
 *
 * UI 改版原型不再使用厚重渐变顶栏，标题随内容一起滚动，所以首页/记录/提醒/我的
 * 四个页面共用这一个头部，避免每个页面各写一套间距。
 */
@Composable
fun PageHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    titleStyle: TextStyle = MaterialTheme.typography.titleLarge,
    action: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = titleStyle,
                color = MaterialTheme.colorScheme.onSurface
            )
            subtitle?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        action?.invoke()
    }
}

/** 页面底部的浅渐变提示卡（记录小提示 / 时间线说明）。 */
@Composable
fun TipCard(
    title: String,
    text: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(15.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFFEBF7F4), Color(0xFFEEF2FF))))
            .border(1.dp, Color(0xFFE1ECEA), shape)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = MaterialTheme.typography.titleMedium.fontSize
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontSize = fontSize),
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

@Composable
fun fadeInItem(
    visible: Boolean = true,
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 250, delayMillis = delayMillis, easing = FastOutSlowInEasing),
        label = "fadeIn"
    )
    val offsetY by animateDpAsState(
        targetValue = if (visible) 0.dp else 8.dp,
        animationSpec = tween(durationMillis = 250, delayMillis = delayMillis, easing = FastOutSlowInEasing),
        label = "fadeInOffset"
    )
    Box(modifier = Modifier.alpha(alpha).offset(y = offsetY)) {
        content()
    }
}

fun Modifier.dashedBorder(
    color: Color,
    width: Dp,
    shape: androidx.compose.foundation.shape.CornerBasedShape,
    dashWidth: Dp = 6.dp,
    gapWidth: Dp = 6.dp
): Modifier = this.drawBehind {
    val density = this@drawBehind
    val radius = shape.topStart.toPx(size, density)
    val half = width.toPx() / 2f
    val path = androidx.compose.ui.graphics.Path().apply {
        addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                left = half,
                top = half,
                right = size.width - half,
                bottom = size.height - half,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius)
            )
        )
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = width.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                intervals = floatArrayOf(dashWidth.toPx(), gapWidth.toPx())
            )
        )
    )
}
