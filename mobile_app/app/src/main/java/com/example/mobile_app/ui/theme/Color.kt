package com.example.mobile_app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColors(
    val primary: Color, val onPrimary: Color, val primaryDark: Color,
    val background: Color, val surface: Color, val fieldBg: Color, val tabContainer: Color,
    val textPrimary: Color, val textSecondary: Color, val textHint: Color,
    val outline: Color, val divider: Color,
    val tagBg: Color, val tagFg: Color,
    val statusActiveBg: Color, val statusActiveFg: Color,
    val statusSoonBg: Color, val statusSoonFg: Color
)

val LightColors = AppColors(
    primary        = Color(0xFF2F6BF6),
    onPrimary      = Color(0xFFFFFFFF),
    primaryDark    = Color(0xFF1E4FD8),
    background     = Color(0xFFF6F7FB),
    surface        = Color(0xFFFFFFFF),
    fieldBg        = Color(0xFFFFFFFF),
    tabContainer   = Color(0xFFEEF1F6),
    textPrimary    = Color(0xFF111827),
    textSecondary  = Color(0xFF6B7280),
    textHint       = Color(0xFF9CA3AF),
    outline        = Color(0xFFE5E7EB),
    divider        = Color(0xFFEDEFF3),
    tagBg          = Color(0xFFF1F3F7),
    tagFg          = Color(0xFF4B5563),
    statusActiveBg = Color(0xFFDCFCE7),
    statusActiveFg = Color(0xFF15803D),
    statusSoonBg   = Color(0xFFFFF3E0),
    statusSoonFg   = Color(0xFFEA580C)
)

val DarkColors = AppColors(
    primary        = Color(0xFF5B8CFF),
    onPrimary      = Color(0xFFFFFFFF),
    primaryDark    = Color(0xFF3F6FE0),
    background     = Color(0xFF0F1115),
    surface        = Color(0xFF171A21),
    fieldBg        = Color(0xFF1E2230),
    tabContainer   = Color(0xFF232735),
    textPrimary    = Color(0xFFF3F4F8),
    textSecondary  = Color(0xFF9AA0AE),
    textHint       = Color(0xFF6B7280),
    outline        = Color(0xFF2C303C),
    divider        = Color(0xFF262A35),
    tagBg          = Color(0xFF232735),
    tagFg          = Color(0xFFC2C7D2),
    statusActiveBg = Color(0xFF16331F),
    statusActiveFg = Color(0xFF4ADE80),
    statusSoonBg   = Color(0xFF3A2410),
    statusSoonFg   = Color(0xFFFB923C)
)

val LocalAppColors = staticCompositionLocalOf { LightColors }

val Primary: Color       @Composable get() = LocalAppColors.current.primary
val OnPrimary: Color     @Composable get() = LocalAppColors.current.onPrimary
val PrimaryDark: Color   @Composable get() = LocalAppColors.current.primaryDark
val Background: Color    @Composable get() = LocalAppColors.current.background
val Surface: Color       @Composable get() = LocalAppColors.current.surface
val FieldBg: Color       @Composable get() = LocalAppColors.current.fieldBg
val TabContainer: Color  @Composable get() = LocalAppColors.current.tabContainer
val TextPrimary: Color   @Composable get() = LocalAppColors.current.textPrimary
val TextSecondary: Color @Composable get() = LocalAppColors.current.textSecondary
val TextHint: Color      @Composable get() = LocalAppColors.current.textHint
val Outline: Color       @Composable get() = LocalAppColors.current.outline
val Divider: Color       @Composable get() = LocalAppColors.current.divider
val TagBg: Color         @Composable get() = LocalAppColors.current.tagBg
val TagFg: Color         @Composable get() = LocalAppColors.current.tagFg
val StatusActiveBg: Color @Composable get() = LocalAppColors.current.statusActiveBg
val StatusActiveFg: Color @Composable get() = LocalAppColors.current.statusActiveFg
val StatusSoonBg: Color   @Composable get() = LocalAppColors.current.statusSoonBg
val StatusSoonFg: Color   @Composable get() = LocalAppColors.current.statusSoonFg

val appColors: AppColors @Composable get() = LocalAppColors.current