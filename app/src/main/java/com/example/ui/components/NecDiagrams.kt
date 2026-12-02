package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.nec.DiagramType
import com.example.ui.theme.LocalNecColors
import com.example.ui.theme.NecSemanticColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MikeHoltDiagramCard(
    diagramType: DiagramType,
    caption: String,
    modifier: Modifier = Modifier
) {
    val necColors = LocalNecColors.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = necColors.blueprintPlate,
        border = BorderStroke(1.dp, necColors.blueprintBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = diagramType.title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = necColors.mikeHoltAccent
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = necColors.mikeHoltAccent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "SCHEMATIC",
                        style = MaterialTheme.typography.labelSmall,
                        color = necColors.mikeHoltAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .semantics { contentDescription = diagramType.title }
            ) {
                drawBlueprintGrid(necColors.blueprintGrid)
                when (diagramType) {
                    DiagramType.WORKING_CLEARANCE -> drawWorkingClearance(necColors)
                    DiagramType.GFCI_CURRENT_BALANCE -> drawGfciBalance(necColors)
                    DiagramType.BRANCH_CIRCUIT_SPACING -> drawWallSpacing(necColors)
                    DiagramType.GROUNDING_BONDING -> drawGroundingBonding(necColors)
                    DiagramType.GROUNDING_ELECTRODE -> drawGroundingElectrodes(necColors)
                    DiagramType.AMPACITY_DERATING -> drawAmpacityDerating(necColors)
                    DiagramType.BOX_FILL_VOLUME -> drawBoxFill(necColors)
                    DiagramType.MOTOR_CIRCUIT_430 -> drawMotorCircuit430(necColors)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Color-coded legend pills matching the active schematic
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val legendItems = when (diagramType) {
                    DiagramType.WORKING_CLEARANCE -> listOf(
                        "Panel Enclosure" to necColors.wireNeutral,
                        "Clear Zone (30\"×3'–4')" to necColors.mikeHoltAccent,
                        "90° Swing & Headroom" to necColors.tomHenryAccent
                    )
                    DiagramType.GFCI_CURRENT_BALANCE -> listOf(
                        "Hot L1 (Out)" to necColors.wireHot,
                        "Neutral (Return)" to necColors.wireNeutral,
                        "Fault Leak ≥5mA" to necColors.wirePhaseB,
                        "Diff. Toroid CT" to necColors.mikeHoltAccent
                    )
                    DiagramType.BRANCH_CIRCUIT_SPACING -> listOf(
                        "Wall / Counter" to necColors.wireNeutral,
                        "Receptacle Outlet" to necColors.tomHenryAccent,
                        "6'/12' or 24\"/48\" Span" to necColors.mikeHoltAccent
                    )
                    DiagramType.GROUNDING_BONDING -> listOf(
                        "Hot L1/L2" to necColors.wireHot,
                        "Neutral (White)" to necColors.wireNeutral,
                        "EGC (Green)" to necColors.wireGround,
                        "MBJ / GEC (Copper)" to necColors.wireBonding
                    )
                    DiagramType.GROUNDING_ELECTRODE -> listOf(
                        "Service Panel" to necColors.wireNeutral,
                        "GEC (Cu)" to necColors.wireBonding,
                        "8' Rods (≥6' Apart)" to necColors.wireGround,
                        "Water / Ufer Bond" to necColors.mikeHoltAccent
                    )
                    DiagramType.AMPACITY_DERATING -> listOf(
                        "90°C THHN Start" to necColors.wireHot,
                        "Derating Factors" to necColors.mikeHoltAccent,
                        "75°C/60°C Lug Cap" to necColors.wirePhaseB
                    )
                    DiagramType.BOX_FILL_VOLUME -> listOf(
                        "Conductors (1×)" to necColors.wireHot,
                        "Device Yoke (2×)" to necColors.tomHenryAccent,
                        "Clamps (1×)" to necColors.mikeHoltAccent,
                        "EGCs (1× up to 4)" to necColors.wireGround
                    )
                    DiagramType.MOTOR_CIRCUIT_430 -> listOf(
                        "OCPD (250% FLC)" to necColors.wirePhaseB,
                        "Wire (125% FLC)" to necColors.wireHot,
                        "Overload (Nameplate)" to necColors.mikeHoltAccent,
                        "Motor Load" to necColors.wireGround
                    )
                }
                legendItems.forEach { (label, dotColor) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(8.dp),
                            shape = CircleShape,
                            color = dotColor
                        ) {}
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8)
            )
        }
    }
}

private fun DrawScope.drawBlueprintGrid(gridColor: Color) {
    val step = size.height / 7f
    var x = 0f
    while (x <= size.width) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += step
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
}

private fun DrawScope.drawWorkingClearance(c: NecSemanticColors) {
    val w = size.width
    val h = size.height
    val dashed = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

    // Back wall
    drawLine(c.wireNeutral.copy(alpha = 0.5f), Offset(w * 0.12f, h * 0.12f), Offset(w * 0.12f, h * 0.88f), 5f)
    // Panelboard
    drawRoundRect(
        color = c.wireNeutral,
        topLeft = Offset(w * 0.13f, h * 0.25f),
        size = Size(w * 0.11f, h * 0.44f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(width = 4f)
    )
    // Breakers inside panel
    for (i in 0..4) {
        val by = h * (0.31f + i * 0.065f)
        drawLine(c.tomHenryAccent, Offset(w * 0.155f, by), Offset(w * 0.215f, by), 4f)
    }

    // Clear working envelope (3 ft - 4 ft depth x 6.5 ft high)
    drawRect(
        color = c.mikeHoltAccent.copy(alpha = 0.14f),
        topLeft = Offset(w * 0.24f, h * 0.14f),
        size = Size(w * 0.56f, h * 0.74f)
    )
    drawRect(
        color = c.mikeHoltAccent,
        topLeft = Offset(w * 0.24f, h * 0.14f),
        size = Size(w * 0.56f, h * 0.74f),
        style = Stroke(width = 3f, pathEffect = dashed)
    )

    // 90-degree door swing arc
    drawArc(
        color = c.tomHenryAccent,
        startAngle = 0f,
        sweepAngle = 90f,
        useCenter = false,
        topLeft = Offset(w * 0.10f, h * 0.35f),
        size = Size(w * 0.28f, w * 0.28f),
        style = Stroke(width = 3f, pathEffect = dashed)
    )
    // Opposing wall (Cond 2/3)
    drawLine(c.wirePhaseB.copy(alpha = 0.85f), Offset(w * 0.82f, h * 0.12f), Offset(w * 0.82f, h * 0.88f), 6f)
    // Floor line
    drawLine(c.wireNeutral.copy(alpha = 0.7f), Offset(w * 0.06f, h * 0.88f), Offset(w * 0.92f, h * 0.88f), 4f)

    // Depth dimension arrow
    val ay = h * 0.50f
    drawLine(c.mikeHoltAccent, Offset(w * 0.26f, ay), Offset(w * 0.78f, ay), 3f)
    drawCircle(c.mikeHoltAccent, 5f, Offset(w * 0.26f, ay))
    drawCircle(c.mikeHoltAccent, 5f, Offset(w * 0.78f, ay))
}

private fun DrawScope.drawGfciBalance(c: NecSemanticColors) {
    val w = size.width
    val h = size.height
    val yHot = h * 0.32f
    val yNeu = h * 0.64f

    // Source box
    drawRoundRect(c.wireNeutral, Offset(w * 0.05f, h * 0.22f), Size(w * 0.14f, h * 0.52f), CornerRadius(6f, 6f), style = Stroke(3f))
    // Load box
    drawRoundRect(c.tomHenryAccent, Offset(w * 0.78f, h * 0.22f), Size(w * 0.16f, h * 0.52f), CornerRadius(6f, 6f), style = Stroke(3f))

    // Hot outgoing wire
    drawLine(c.wireHot, Offset(w * 0.19f, yHot), Offset(w * 0.78f, yHot), 5f, StrokeCap.Round)
    // Neutral returning wire
    drawLine(c.wireNeutral, Offset(w * 0.19f, yNeu), Offset(w * 0.78f, yNeu), 5f, StrokeCap.Round)

    // Differential sensing toroid CT around both wires
    drawOval(
        color = c.mikeHoltAccent,
        topLeft = Offset(w * 0.41f, h * 0.15f),
        size = Size(w * 0.15f, h * 0.66f),
        style = Stroke(width = 5f)
    )
    // Trip solenoid below toroid
    drawLine(c.mikeHoltAccent, Offset(w * 0.485f, h * 0.81f), Offset(w * 0.485f, h * 0.90f), 3f)
    drawLine(c.mikeHoltAccent, Offset(w * 0.30f, h * 0.90f), Offset(w * 0.485f, h * 0.90f), 3f)
    drawLine(c.mikeHoltAccent, Offset(w * 0.30f, h * 0.32f), Offset(w * 0.30f, h * 0.90f), 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f))
    // Trip contact points
    drawCircle(c.tomHenryAccent, 6f, Offset(w * 0.30f, yHot))
    drawCircle(c.tomHenryAccent, 6f, Offset(w * 0.30f, yNeu))

    // Fault leakage path to earth from load
    drawLine(c.wirePhaseB, Offset(w * 0.86f, h * 0.74f), Offset(w * 0.86f, h * 0.88f), 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f))
    // Ground symbol
    drawLine(c.wireGround, Offset(w * 0.80f, h * 0.88f), Offset(w * 0.92f, h * 0.88f), 4f)
    drawLine(c.wireGround, Offset(w * 0.83f, h * 0.93f), Offset(w * 0.89f, h * 0.93f), 3f)
}

private fun DrawScope.drawWallSpacing(c: NecSemanticColors) {
    val w = size.width
    val h = size.height
    val wallY = h * 0.44f
    val dashed = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

    // Continuous wall line with doorway gap on left
    drawLine(c.wireNeutral.copy(alpha = 0.4f), Offset(w * 0.06f, wallY), Offset(w * 0.16f, wallY), 3f, pathEffect = dashed)
    drawLine(c.wireNeutral, Offset(w * 0.16f, wallY), Offset(w * 0.92f, wallY), 6f, StrokeCap.Round)

    // 3 receptacle symbols along wall (6ft, +12ft, +12ft)
    val outlets = listOf(w * 0.32f, w * 0.60f, w * 0.84f)
    outlets.forEach { ox ->
        drawCircle(c.tomHenryAccent, 11f, Offset(ox, wallY), style = Stroke(3.5f))
        drawLine(c.tomHenryAccent, Offset(ox - 6f, wallY - 14f), Offset(ox - 6f, wallY + 14f), 2.5f)
        drawLine(c.tomHenryAccent, Offset(ox + 6f, wallY - 14f), Offset(ox + 6f, wallY + 14f), 2.5f)
    }

    // Dimension arcs / spans (6 ft max from door, 12 ft max between outlets)
    val dimY = h * 0.72f
    drawLine(c.mikeHoltAccent, Offset(w * 0.16f, dimY), Offset(w * 0.32f, dimY), 3f)
    drawLine(c.mikeHoltAccent, Offset(w * 0.32f, dimY), Offset(w * 0.60f, dimY), 3f)
    drawLine(c.mikeHoltAccent, Offset(w * 0.60f, dimY), Offset(w * 0.84f, dimY), 3f)
    listOf(w * 0.16f, w * 0.32f, w * 0.60f, w * 0.84f, w * 0.92f).forEach { tx ->
        drawLine(c.mikeHoltAccent.copy(alpha = 0.6f), Offset(tx, wallY + 18f), Offset(tx, dimY + 8f), 2f, pathEffect = dashed)
        drawCircle(c.mikeHoltAccent, 4.5f, Offset(tx, dimY))
    }

    // Countertop bar above (24"/48" illustration)
    drawRoundRect(
        color = c.mikeHoltAccent.copy(alpha = 0.22f),
        topLeft = Offset(w * 0.16f, h * 0.12f),
        size = Size(w * 0.76f, h * 0.14f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = c.mikeHoltAccent,
        topLeft = Offset(w * 0.16f, h * 0.12f),
        size = Size(w * 0.76f, h * 0.14f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(2.5f)
    )
}

private fun DrawScope.drawGroundingBonding(c: NecSemanticColors) {
    val w = size.width
    val h = size.height

    // Main Service Panel (Left)
    drawRoundRect(c.wireNeutral, Offset(w * 0.06f, h * 0.12f), Size(w * 0.34f, h * 0.64f), CornerRadius(8f, 8f), style = Stroke(4f))
    // Subpanel (Right)
    drawRoundRect(c.mikeHoltAccent, Offset(w * 0.60f, h * 0.12f), Size(w * 0.34f, h * 0.64f), CornerRadius(8f, 8f), style = Stroke(4f))

    // Service panel neutral bus + ground bus + MBJ jumper
    drawRect(c.wireNeutral, Offset(w * 0.12f, h * 0.26f), Size(w * 0.06f, h * 0.34f))
    drawRect(c.wireGround, Offset(w * 0.28f, h * 0.26f), Size(w * 0.06f, h * 0.34f))
    // Main Bonding Jumper (Solid Copper/Green bridge)
    drawLine(c.wireBonding, Offset(w * 0.18f, h * 0.43f), Offset(w * 0.28f, h * 0.43f), 7f, StrokeCap.Round)

    // Subpanel neutral bus (FLOATING/ISOLATED) + ground bus (BONDED to can)
    drawRect(c.wireNeutral, Offset(w * 0.66f, h * 0.26f), Size(w * 0.06f, h * 0.34f))
    drawRect(c.wireGround, Offset(w * 0.82f, h * 0.26f), Size(w * 0.06f, h * 0.34f))
    // Red X showing NO bonding jumper in subpanel
    val xCenter = w * 0.77f
    val yCenter = h * 0.43f
    drawLine(c.wirePhaseB, Offset(xCenter - 10f, yCenter - 10f), Offset(xCenter + 10f, yCenter + 10f), 4f)
    drawLine(c.wirePhaseB, Offset(xCenter + 10f, yCenter - 10f), Offset(xCenter - 10f, yCenter + 10f), 4f)

    // 4-wire feeder between Main & Subpanel
    drawLine(c.wireHot, Offset(w * 0.40f, h * 0.24f), Offset(w * 0.60f, h * 0.24f), 4.5f)
    drawLine(c.wirePhaseB, Offset(w * 0.40f, h * 0.34f), Offset(w * 0.60f, h * 0.34f), 4.5f)
    drawLine(c.wireNeutral, Offset(w * 0.40f, h * 0.48f), Offset(w * 0.60f, h * 0.48f), 4.5f)
    drawLine(c.wireGround, Offset(w * 0.40f, h * 0.60f), Offset(w * 0.60f, h * 0.60f), 4.5f)

    // GEC down to earth electrode at Service Panel ONLY
    drawLine(c.wireBonding, Offset(w * 0.23f, h * 0.76f), Offset(w * 0.23f, h * 0.90f), 4.5f)
    drawLine(c.wireGround, Offset(w * 0.15f, h * 0.90f), Offset(w * 0.31f, h * 0.90f), 4f)
    drawLine(c.wireGround, Offset(w * 0.18f, h * 0.95f), Offset(w * 0.28f, h * 0.95f), 3f)
}

private fun DrawScope.drawGroundingElectrodes(c: NecSemanticColors) {
    val w = size.width
    val h = size.height
    val gradeY = h * 0.48f

    // Finished grade earth line
    drawLine(c.wireGround.copy(alpha = 0.8f), Offset(w * 0.04f, gradeY), Offset(w * 0.96f, gradeY), 4f)

    // Service panel above grade
    drawRoundRect(c.wireNeutral, Offset(w * 0.08f, h * 0.10f), Size(w * 0.16f, h * 0.32f), CornerRadius(5f, 5f), style = Stroke(3.5f))

    // GEC bus wire running to all electrodes
    drawLine(c.wireBonding, Offset(w * 0.16f, h * 0.42f), Offset(w * 0.16f, h * 0.56f), 4.5f)
    drawLine(c.wireBonding, Offset(w * 0.16f, h * 0.56f), Offset(w * 0.84f, h * 0.56f), 4.5f)

    // Water pipe electrode (left)
    drawRect(c.mikeHoltAccent, Offset(w * 0.24f, h * 0.64f), Size(w * 0.16f, 10f))
    drawLine(c.wireBonding, Offset(w * 0.32f, h * 0.56f), Offset(w * 0.32f, h * 0.64f), 3.5f)

    // Ground rod 1 & Ground rod 2 (8 ft vertical, ≥ 6 ft apart)
    val rod1X = w * 0.54f
    val rod2X = w * 0.82f
    drawLine(c.wireGround, Offset(rod1X, h * 0.50f), Offset(rod1X, h * 0.92f), 6f, StrokeCap.Round)
    drawLine(c.wireGround, Offset(rod2X, h * 0.50f), Offset(rod2X, h * 0.92f), 6f, StrokeCap.Round)
    drawCircle(c.tomHenryAccent, 6f, Offset(rod1X, h * 0.56f))
    drawCircle(c.tomHenryAccent, 6f, Offset(rod2X, h * 0.56f))

    // 6-ft spacing dimension arrow
    drawLine(c.mikeHoltAccent, Offset(rod1X + 8f, h * 0.78f), Offset(rod2X - 8f, h * 0.78f), 3f)
    drawCircle(c.mikeHoltAccent, 4.5f, Offset(rod1X + 8f, h * 0.78f))
    drawCircle(c.mikeHoltAccent, 4.5f, Offset(rod2X - 8f, h * 0.78f))
}

private fun DrawScope.drawAmpacityDerating(c: NecSemanticColors) {
    val w = size.width
    val h = size.height

    // 3 Pipeline stages: 90°C Start -> Derate Factors -> 75°C Terminal Cap
    val stageW = w * 0.24f
    val stageH = h * 0.44f
    val yTop = h * 0.28f

    // Stage 1: 90C THHN Bundle
    drawRoundRect(c.wireHot.copy(alpha = 0.18f), Offset(w * 0.05f, yTop), Size(stageW, stageH), CornerRadius(10f, 10f))
    drawRoundRect(c.wireHot, Offset(w * 0.05f, yTop), Size(stageW, stageH), CornerRadius(10f, 10f), style = Stroke(3f))
    // Conduit cross section with 6 wires inside
    val cx = w * 0.17f
    val cy = h * 0.50f
    drawCircle(c.wireHot, 24f, Offset(cx, cy), style = Stroke(3f))
    listOf(
        Offset(-8f, -8f), Offset(8f, -8f), Offset(-10f, 5f),
        Offset(10f, 5f), Offset(0f, 12f), Offset(0f, -12f)
    ).forEach { delta ->
        drawCircle(c.tomHenryAccent, 5f, Offset(cx + delta.x, cy + delta.y))
    }

    // Arrow 1 -> 2
    drawLine(c.wireNeutral, Offset(w * 0.29f, cy), Offset(w * 0.38f, cy), 3.5f)
    drawCircle(c.wireNeutral, 4.5f, Offset(w * 0.38f, cy))

    // Stage 2: Ambient × Bundling Gate
    drawRoundRect(c.mikeHoltAccent.copy(alpha = 0.18f), Offset(w * 0.38f, yTop), Size(stageW, stageH), CornerRadius(10f, 10f))
    drawRoundRect(c.mikeHoltAccent, Offset(w * 0.38f, yTop), Size(stageW, stageH), CornerRadius(10f, 10f), style = Stroke(3f))
    // Thermometric bars
    drawRect(c.mikeHoltAccent, Offset(w * 0.43f, h * 0.38f), Size(w * 0.14f, 10f))
    drawRect(c.tomHenryAccent, Offset(w * 0.43f, h * 0.50f), Size(w * 0.10f, 10f))
    drawRect(c.wireGround, Offset(w * 0.43f, h * 0.62f), Size(w * 0.07f, 10f))

    // Arrow 2 -> 3
    drawLine(c.wireNeutral, Offset(w * 0.62f, cy), Offset(w * 0.71f, cy), 3.5f)
    drawCircle(c.wireNeutral, 4.5f, Offset(w * 0.71f, cy))

    // Stage 3: 75°C / 60°C Terminal Cap
    drawRoundRect(c.wirePhaseB.copy(alpha = 0.18f), Offset(w * 0.71f, yTop), Size(stageW, stageH), CornerRadius(10f, 10f))
    drawRoundRect(c.wirePhaseB, Offset(w * 0.71f, yTop), Size(stageW, stageH), CornerRadius(10f, 10f), style = Stroke(3f))
    // Terminal lug symbol
    drawRoundRect(c.wireNeutral, Offset(w * 0.78f, h * 0.38f), Size(w * 0.10f, h * 0.24f), CornerRadius(4f, 4f), style = Stroke(3f))
    drawCircle(c.wirePhaseB, 8f, Offset(w * 0.83f, cy))
}

private fun DrawScope.drawBoxFill(c: NecSemanticColors) {
    val w = size.width
    val h = size.height

    // 4" Square Metal Outlet Box
    drawRoundRect(c.wireNeutral.copy(alpha = 0.10f), Offset(w * 0.14f, h * 0.14f), Size(w * 0.42f, h * 0.72f), CornerRadius(8f, 8f))
    drawRoundRect(c.wireNeutral, Offset(w * 0.14f, h * 0.14f), Size(w * 0.42f, h * 0.72f), CornerRadius(8f, 8f), style = Stroke(4f))

    // Internal cable clamps (top/bottom)
    drawRect(c.mikeHoltAccent, Offset(w * 0.20f, h * 0.16f), Size(w * 0.08f, 10f))
    drawRect(c.mikeHoltAccent, Offset(w * 0.20f, h * 0.80f), Size(w * 0.08f, 10f))

    // Entering insulated conductors (1x each)
    drawLine(c.wireHot, Offset(w * 0.22f, h * 0.04f), Offset(w * 0.22f, h * 0.42f), 4.5f)
    drawLine(c.wireNeutral, Offset(w * 0.26f, h * 0.04f), Offset(w * 0.26f, h * 0.42f), 4.5f)
    drawLine(c.wireGround, Offset(w * 0.30f, h * 0.04f), Offset(w * 0.30f, h * 0.78f), 4f)

    // Device strap / duplex yoke (2x allowance)
    drawRoundRect(c.tomHenryAccent, Offset(w * 0.38f, h * 0.24f), Size(w * 0.12f, h * 0.52f), CornerRadius(6f, 6f), style = Stroke(3.5f))
    drawCircle(c.tomHenryAccent, 8f, Offset(w * 0.44f, h * 0.38f), style = Stroke(2.5f))
    drawCircle(c.tomHenryAccent, 8f, Offset(w * 0.44f, h * 0.62f), style = Stroke(2.5f))

    // Conduit Fill Cross-Section (Right side: 40% Fill)
    val ccx = w * 0.78f
    val ccy = h * 0.50f
    val r = h * 0.30f
    drawCircle(c.mikeHoltAccent.copy(alpha = 0.14f), r, Offset(ccx, ccy))
    drawCircle(c.mikeHoltAccent, r, Offset(ccx, ccy), style = Stroke(4f))
    // 4 conductors inside conduit occupying ~40%
    drawCircle(c.wireHot, r * 0.26f, Offset(ccx - r * 0.34f, ccy - r * 0.24f))
    drawCircle(c.wirePhaseB, r * 0.26f, Offset(ccx + r * 0.34f, ccy - r * 0.24f))
    drawCircle(c.wireNeutral, r * 0.26f, Offset(ccx - r * 0.24f, ccy + r * 0.34f))
    drawCircle(c.wireGround, r * 0.18f, Offset(ccx + r * 0.32f, ccy + r * 0.32f))
}

private fun DrawScope.drawMotorCircuit430(c: NecSemanticColors) {
    val w = size.width
    val h = size.height
    val midY = h * 0.50f

    // 4 sequential blocks: OCPD (250%) -> Conductors (125%) -> Overload (Nameplate) -> Motor
    val nodes = listOf(
        Triple(w * 0.06f, w * 0.18f, c.wirePhaseB),
        Triple(w * 0.30f, w * 0.18f, c.wireHot),
        Triple(w * 0.54f, w * 0.18f, c.mikeHoltAccent)
    )

    // Connecting bus line
    drawLine(c.wireHot, Offset(w * 0.24f, midY), Offset(w * 0.30f, midY), 4.5f)
    drawLine(c.wireHot, Offset(w * 0.48f, midY), Offset(w * 0.54f, midY), 4.5f)
    drawLine(c.wireHot, Offset(w * 0.72f, midY), Offset(w * 0.79f, midY), 4.5f)

    nodes.forEachIndexed { idx, (x, bw, color) ->
        drawRoundRect(color.copy(alpha = 0.18f), Offset(x, h * 0.28f), Size(bw, h * 0.44f), CornerRadius(8f, 8f))
        drawRoundRect(color, Offset(x, h * 0.28f), Size(bw, h * 0.44f), CornerRadius(8f, 8f), style = Stroke(3f))
        if (idx == 0) {
            // Breaker arc symbol
            drawArc(color, 180f, 180f, false, Offset(x + bw * 0.25f, midY - 12f), Size(bw * 0.5f, 24f), style = Stroke(3f))
        } else if (idx == 1) {
            // 3-phase wire tick marks
            for (t in -1..1) {
                drawLine(color, Offset(x + bw * 0.5f + t * 14f, midY - 16f), Offset(x + bw * 0.5f + t * 14f + 6f, midY + 16f), 3f)
            }
        } else {
            // Thermal overload heater squiggle
            drawLine(color, Offset(x + bw * 0.22f, midY), Offset(x + bw * 0.40f, midY - 14f), 3.5f)
            drawLine(color, Offset(x + bw * 0.40f, midY - 14f), Offset(x + bw * 0.60f, midY + 14f), 3.5f)
            drawLine(color, Offset(x + bw * 0.60f, midY + 14f), Offset(x + bw * 0.78f, midY), 3.5f)
        }
    }

    // 3-phase Motor circle on right
    val mx = w * 0.87f
    drawCircle(c.wireGround.copy(alpha = 0.18f), h * 0.22f, Offset(mx, midY))
    drawCircle(c.wireGround, h * 0.22f, Offset(mx, midY), style = Stroke(4f))
    // Inner rotor
    drawCircle(c.wireGround, h * 0.08f, Offset(mx, midY), style = Stroke(2.5f))
}
