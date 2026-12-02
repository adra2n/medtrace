package com.yy.medtrace.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 主色调：青绿 → 靛蓝。Primary 保持 WCAG AA 对比度（≥ 4.5:1 vs 白）用于文字，
// 更亮的 PrimaryVivid 只用于渐变、按钮底和强调图标。
val Primary = Color(0xFF0B7D70)          // 深青绿主色（文字 / 主按钮）
val PrimaryVivid = Color(0xFF0E9F8A)     // 渐变起点
val PrimaryGradientEnd = Color(0xFF24B3A4) // 渐变中段
val AccentBlue = Color(0xFF5B7CFA)       // 渐变终点 / 辅助点缀

// 强调色：琥珀，用于异常指标警示
val Accent = Color(0xFFF5A524)
val AccentLight = Color(0xFFFFD79A)

// 背景色
val Background = Color(0xFFF6F9FC)    // 页面背景（冷调浅灰蓝）
val Surface = Color(0xFFFFFFFF)       // 卡片背景
val BackgroundDark = Color(0xFF0D1117) // 深色背景

// 文本颜色
val TextPrimary = Color(0xFF12212B)    // 一级标题
val TextSecondary = Color(0xFF6B7C88)  // 正文
val TextDisabled = Color(0xFF6B7C88)   // 说明文字（4.5:1 vs Background）

// 边框
val Border = Color(0xFFE8EFF3)         // 发丝边框

// 功能色
val Success = Color(0xFF2E9E5B)  // 成功状态（绿）
val Error = Color(0xFFD64550)    // 错误状态（红）
val Info = Color(0xFF2196F3)     // 信息状态（蓝）
val Healthy = Color(0xFF2E7D32)  // 健康/正常（深绿，5.1:1 vs 白）
val Reminder = Color(0xFFFF9800) // 提醒/待办（橙）
val NoStatus = Color(0xFF9E9E9E) // 无状态/未设置（灰）
val Urgent = Color(0xFFD84315)   // 紧急/重要（深红橙，4.5:1 vs 白）

// 卡片底色
val CardSecondary = Color(0xFFE6F6F2)   // 次级卡片底（薄荷绿）

// 深色模式颜色
val SurfaceDark = Color(0xFF161B22)     // 深色模式表面
val SurfaceVariantDark = Color(0xFF21262D) // 深色模式变体表面
val OnSurfaceDark = Color(0xFFC9D1D9)   // 深色模式文本

// 家庭成员卡片配色
data class MemberCardColorSet(
    val bg: Color,
    val content: Color
)

// 家庭成员卡片配色映射。
// 此前是 @Composable 函数，每次调用都新建 Map —— 而它在 LazyRow 的每个 item 里都会被调用，
// 滚动时持续分配对象。改为顶层常量后只在明暗切换时选择一次。
private val LightMemberCardColors = mapOf(
    "self" to MemberCardColorSet(bg = CardSecondary, content = Primary),
    "child" to MemberCardColorSet(bg = Color(0xFFEBF0FF), content = Color(0xFF4F68D8)),
    "female" to MemberCardColorSet(bg = Color(0xFFFCEBF3), content = Color(0xFFB03A6E)),
    "elderMale" to MemberCardColorSet(bg = Color(0xFFEEF2F5), content = Color(0xFF5B6B77))
)

private val DarkMemberCardColors = mapOf(
    "self" to MemberCardColorSet(bg = Primary.copy(alpha = 0.15f), content = Primary),
    "child" to MemberCardColorSet(bg = Healthy.copy(alpha = 0.15f), content = Healthy),
    "female" to MemberCardColorSet(
        bg = Color(0xFFB03A6E).copy(alpha = 0.15f),
        content = Color(0xFFB03A6E)
    ),
    "elderMale" to MemberCardColorSet(
        bg = Color(0xFF9E9E9E).copy(alpha = 0.15f),
        content = Color(0xFF444444)
    )
)

// 健康标签颜色
data class HealthTagColorSet(
    val bg: Color,
    val content: Color
)

private val LightHealthTagColors = mapOf(
    "allergy" to HealthTagColorSet(bg = Color(0xFFFFEBEE), content = Color(0xFFD32F2F)),
    "chronic" to HealthTagColorSet(bg = Color(0xFFFFF3E0), content = Color(0xFFF57C00)),
    "medication" to HealthTagColorSet(bg = CardSecondary, content = Primary),
    "default" to HealthTagColorSet(bg = Color(0xFFF5F5F5), content = Color(0xFF757575))
)

private val DarkHealthTagColors = mapOf(
    "allergy" to HealthTagColorSet(
        bg = Color(0xFFD32F2F).copy(alpha = 0.15f),
        content = Color(0xFFD32F2F)
    ),
    "chronic" to HealthTagColorSet(
        bg = Color(0xFFF57C00).copy(alpha = 0.15f),
        content = Color(0xFFF57C00)
    ),
    "medication" to HealthTagColorSet(bg = Primary.copy(alpha = 0.15f), content = Primary),
    "default" to HealthTagColorSet(
        bg = Color(0xFF757575).copy(alpha = 0.15f),
        content = Color(0xFF757575)
    )
)

/** 按明暗主题取当前健康标签配色表（常量表，不产生额外分配）。 */
@Composable
fun healthTagColorSets(): Map<String, HealthTagColorSet> =
    if (LocalIsDark.current) DarkHealthTagColors else LightHealthTagColors

/** 按明暗主题取当前成员卡片配色表（常量表，不产生额外分配）。 */
@Composable
fun memberCardColorSets(): Map<String, MemberCardColorSet> =
    if (LocalIsDark.current) DarkMemberCardColors else LightMemberCardColors

// 语义扩展
val androidx.compose.material3.ColorScheme.caption
    @Composable get() = if (LocalIsDark.current) Color(0xFF8B949E) else TextDisabled
