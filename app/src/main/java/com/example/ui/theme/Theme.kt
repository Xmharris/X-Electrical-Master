package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class NecSemanticColors(
    val blueprintPlate: Color,
    val blueprintGrid: Color,
    val blueprintBorder: Color,
    val wireHot: Color,
    val wirePhaseB: Color,
    val wireNeutral: Color,
    val wireGround: Color,
    val wireBonding: Color,
    val mikeHoltAccent: Color,
    val tomHenryAccent: Color,
    val masteryGreen: Color,
    val cautionAmber: Color
)

val LocalNecColors = staticCompositionLocalOf {
    NecSemanticColors(
        blueprintPlate = BlueprintPlateBg,
        blueprintGrid = BlueprintGridDark,
        blueprintBorder = BlueprintPlateBorder,
        wireHot = WireHotBlack,
        wirePhaseB = WireHotRed,
        wireNeutral = WireNeutralWhite,
        wireGround = WireGroundGreen,
        wireBonding = WireBondingCopper,
        mikeHoltAccent = BlueprintCyan,
        tomHenryAccent = AmberGold,
        masteryGreen = GroundGreen,
        cautionAmber = AmberGoldBright
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = AmberOnDark,
    primaryContainer = AmberContainerDark,
    onPrimaryContainer = AmberGoldBright,
    secondary = BlueprintCyan,
    onSecondary = BlueprintOnDark,
    secondaryContainer = BlueprintContainerDark,
    onSecondaryContainer = BlueprintCyan,
    tertiary = GroundGreen,
    onTertiary = Color(0xFF002116),
    tertiaryContainer = GroundContainerDark,
    onTertiaryContainer = Color(0xFF6EE7B7),
    error = FaultRed,
    onError = Color(0xFF3B080A),
    errorContainer = FaultContainerDark,
    onErrorContainer = Color(0xFFFCA5A5),
    background = SwitchgearBg,
    onBackground = SwitchgearOnSurface,
    surface = SwitchgearSurface,
    onSurface = SwitchgearOnSurface,
    surfaceVariant = SwitchgearSurfaceHigh,
    onSurfaceVariant = SwitchgearOnSurfaceMuted,
    surfaceContainerLowest = SwitchgearBg,
    surfaceContainerLow = SwitchgearSurface,
    surfaceContainer = SwitchgearSurfaceHigh,
    surfaceContainerHigh = SwitchgearSurfaceHighest,
    surfaceContainerHighest = Color(0xFF2A3E63),
    outline = SwitchgearOutline,
    outlineVariant = SwitchgearOutlineSubtle
)

private val LightColorScheme = lightColorScheme(
    primary = AmberCopperDeep,
    onPrimary = Color.White,
    primaryContainer = AmberContainerLight,
    onPrimaryContainer = Color(0xFF451A03),
    secondary = BlueprintCyanDeep,
    onSecondary = Color.White,
    secondaryContainer = BlueprintContainerLight,
    onSecondaryContainer = Color(0xFF082F49),
    tertiary = GroundGreenDeep,
    onTertiary = Color.White,
    tertiaryContainer = GroundContainerLight,
    onTertiaryContainer = Color(0xFF022C22),
    error = FaultRedDeep,
    onError = Color.White,
    errorContainer = FaultContainerLight,
    onErrorContainer = Color(0xFF450A0A),
    background = BlueprintPaperBg,
    onBackground = BlueprintPaperOnSurface,
    surface = BlueprintPaperSurface,
    onSurface = BlueprintPaperOnSurface,
    surfaceVariant = BlueprintPaperHigh,
    onSurfaceVariant = BlueprintPaperOnSurfaceMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = BlueprintPaperBg,
    surfaceContainer = BlueprintPaperHigh,
    surfaceContainerHigh = BlueprintPaperHighest,
    surfaceContainerHighest = Color(0xFFCFDCEB),
    outline = BlueprintPaperOutline,
    outlineVariant = BlueprintPaperOutlineSubtle
)

val NecShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NecMasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val necColors = NecSemanticColors(
        blueprintPlate = BlueprintPlateBg,
        blueprintGrid = BlueprintGridDark,
        blueprintBorder = BlueprintPlateBorder,
        wireHot = WireHotBlack,
        wirePhaseB = WireHotRed,
        wireNeutral = WireNeutralWhite,
        wireGround = WireGroundGreen,
        wireBonding = WireBondingCopper,
        mikeHoltAccent = if (darkTheme) BlueprintCyan else BlueprintCyanDeep,
        tomHenryAccent = if (darkTheme) AmberGold else AmberCopperDeep,
        masteryGreen = if (darkTheme) GroundGreen else GroundGreenDeep,
        cautionAmber = if (darkTheme) AmberGoldBright else AmberCopperDeep
    )

    CompositionLocalProvider(LocalNecColors provides necColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NecTypography,
            shapes = NecShapes,
            content = content
        )
    }
}
