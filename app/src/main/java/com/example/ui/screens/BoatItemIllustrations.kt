package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.story.CollectedItem
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.ColdTeal
import com.example.ui.theme.MistGray
import com.example.ui.theme.MoonlightSilver

@Composable
fun BoatObjectCanvasArtwork(
    item: CollectedItem,
    glowPulse: Float,
    isCloseUp: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        when (item) {
            CollectedItem.FLASHLIGHT -> drawFlashlightArtwork(glowPulse, isCloseUp)
            CollectedItem.COAT -> drawCoatArtwork(glowPulse, isCloseUp)
            CollectedItem.RING -> drawRingArtwork(glowPulse, isCloseUp)
            CollectedItem.GHAITH_PHONE -> Unit
        }
    }
}

private fun DrawScope.drawFlashlightArtwork(glowPulse: Float, isCloseUp: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f

    if (isCloseUp) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ColdTeal.copy(alpha = 0.24f * glowPulse),
                    AmberLantern.copy(alpha = 0.08f * glowPulse),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = minOf(w, h) * 0.48f
            ),
            radius = minOf(w, h) * 0.48f,
            center = Offset(cx, cy)
        )
    }

    rotate(degrees = -26f, pivot = Offset(cx, cy)) {
        val bodyLen = w * 0.48f
        val bodyThick = h * 0.16f
        val left = cx - bodyLen * 0.58f
        val top = cy - bodyThick * 0.5f

        // Faint residual beam cone from glass lens
        val beamPath = Path().apply {
            moveTo(left + bodyLen + w * 0.06f, cy - bodyThick * 0.46f)
            lineTo(left + bodyLen + w * 0.36f, cy - bodyThick * 1.45f)
            lineTo(left + bodyLen + w * 0.36f, cy + bodyThick * 1.45f)
            lineTo(left + bodyLen + w * 0.06f, cy + bodyThick * 0.46f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    ColdTeal.copy(alpha = 0.32f * glowPulse),
                    Color.Transparent
                ),
                startX = left + bodyLen,
                endX = left + bodyLen + w * 0.36f
            )
        )

        // Metallic cylindrical handle
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF455061),
                    Color(0xFF1F2733),
                    Color(0xFF0E131A)
                ),
                startY = top,
                endY = top + bodyThick
            ),
            topLeft = Offset(left, top),
            size = Size(bodyLen, bodyThick),
            cornerRadius = CornerRadius(bodyThick * 0.25f, bodyThick * 0.25f)
        )

        // Knurled grip lines
        val gripCount = 5
        for (i in 1..gripCount) {
            val gx = left + bodyLen * (0.20f + i * 0.09f)
            drawLine(
                color = Color(0xFF0A0E14),
                start = Offset(gx, top + bodyThick * 0.14f),
                end = Offset(gx, top + bodyThick * 0.86f),
                strokeWidth = (w * 0.012f).coerceAtLeast(1.5f)
            )
        }

        // Power switch accent
        drawRoundRect(
            color = AmberLantern.copy(alpha = 0.78f),
            topLeft = Offset(left + bodyLen * 0.68f, top - bodyThick * 0.14f),
            size = Size(bodyLen * 0.14f, bodyThick * 0.20f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Flared bezel head
        val headWidth = bodyLen * 0.26f
        val headHeight = bodyThick * 1.48f
        val headLeft = left + bodyLen - headWidth * 0.22f
        val headTop = cy - headHeight * 0.5f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF6B778A),
                    Color(0xFF283242),
                    Color(0xFF101620)
                ),
                startY = headTop,
                endY = headTop + headHeight
            ),
            topLeft = Offset(headLeft, headTop),
            size = Size(headWidth, headHeight),
            cornerRadius = CornerRadius(headHeight * 0.18f, headHeight * 0.18f)
        )

        // Glass lens glint
        drawOval(
            color = ColdTeal.copy(alpha = 0.65f + 0.25f * glowPulse),
            topLeft = Offset(headLeft + headWidth * 0.72f, headTop + headHeight * 0.10f),
            size = Size(headWidth * 0.24f, headHeight * 0.80f)
        )
    }
}

private fun DrawScope.drawCoatArtwork(glowPulse: Float, isCloseUp: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f

    if (isCloseUp) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    MoonlightSilver.copy(alpha = 0.16f * glowPulse),
                    ColdTeal.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = minOf(w, h) * 0.46f
            ),
            radius = minOf(w, h) * 0.46f,
            center = Offset(cx, cy)
        )
    }

    // Draped winter coat silhouette
    val coatPath = Path().apply {
        moveTo(cx - w * 0.12f, cy - h * 0.28f)
        lineTo(cx + w * 0.12f, cy - h * 0.28f)
        lineTo(cx + w * 0.30f, cy - h * 0.14f)
        lineTo(cx + w * 0.34f, cy + h * 0.24f)
        lineTo(cx + w * 0.20f, cy + h * 0.27f)
        lineTo(cx + w * 0.17f, cy + h * 0.06f)
        lineTo(cx + w * 0.19f, cy + h * 0.31f)
        lineTo(cx - w * 0.19f, cy + h * 0.31f)
        lineTo(cx - w * 0.17f, cy + h * 0.06f)
        lineTo(cx - w * 0.20f, cy + h * 0.27f)
        lineTo(cx - w * 0.34f, cy + h * 0.24f)
        lineTo(cx - w * 0.30f, cy - h * 0.14f)
        close()
    }

    drawPath(
        path = coatPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF283447),
                Color(0xFF1A2230),
                Color(0xFF0E131D)
            ),
            startY = cy - h * 0.30f,
            endY = cy + h * 0.32f
        )
    )

    drawPath(
        path = coatPath,
        color = MoonlightSilver.copy(alpha = 0.38f + 0.14f * glowPulse),
        style = Stroke(width = (w * 0.014f).coerceAtLeast(1.8f))
    )

    // Folded collar / lapels
    val collarLeft = Path().apply {
        moveTo(cx - w * 0.11f, cy - h * 0.28f)
        lineTo(cx, cy - h * 0.08f)
        lineTo(cx - w * 0.12f, cy - h * 0.06f)
        close()
    }
    val collarRight = Path().apply {
        moveTo(cx + w * 0.11f, cy - h * 0.28f)
        lineTo(cx, cy - h * 0.08f)
        lineTo(cx + w * 0.12f, cy - h * 0.06f)
        close()
    }
    drawPath(collarLeft, color = Color(0xFF35445C))
    drawPath(collarRight, color = Color(0xFF35445C))

    // Center placket seam + buttons
    drawLine(
        color = Color(0xFF090D14),
        start = Offset(cx, cy - h * 0.08f),
        end = Offset(cx, cy + h * 0.30f),
        strokeWidth = (w * 0.012f).coerceAtLeast(1.5f)
    )
    for (idx in 0..2) {
        val by = cy - h * 0.01f + idx * (h * 0.10f)
        drawCircle(
            color = AmberLantern.copy(alpha = 0.72f),
            radius = (minOf(w, h) * 0.022f).coerceAtLeast(2.2f),
            center = Offset(cx + w * 0.025f, by)
        )
    }

    // Damp moonlight fold highlight
    drawLine(
        color = MistGray.copy(alpha = 0.28f * glowPulse),
        start = Offset(cx - w * 0.14f, cy + h * 0.06f),
        end = Offset(cx - w * 0.06f, cy + h * 0.24f),
        strokeWidth = (w * 0.010f).coerceAtLeast(1.2f),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawRingArtwork(glowPulse: Float, isCloseUp: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f

    // Warm golden-amber halo around Bouchra's ring
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                AmberLantern.copy(alpha = if (isCloseUp) 0.34f * glowPulse else 0.45f * glowPulse),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = minOf(w, h) * if (isCloseUp) 0.46f else 0.48f
        ),
        radius = minOf(w, h) * if (isCloseUp) 0.46f else 0.48f,
        center = Offset(cx, cy)
    )

    val ringW = minOf(w, h) * 0.52f
    val ringH = minOf(w, h) * 0.34f
    val strokeW = (minOf(w, h) * 0.095f).coerceAtLeast(3.5f)

    // Back shadow rim
    drawOval(
        color = Color(0xFF4D3510),
        topLeft = Offset(cx - ringW * 0.5f, cy - ringH * 0.5f + strokeW * 0.28f),
        size = Size(ringW, ringH),
        style = Stroke(width = strokeW)
    )

    // Brushed gold/silver band
    drawOval(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFF6D58E),
                AmberLantern,
                Color(0xFFB37D2A),
                Color(0xFFF9E4B7)
            ),
            start = Offset(cx - ringW * 0.5f, cy - ringH * 0.5f),
            end = Offset(cx + ringW * 0.5f, cy + ringH * 0.5f)
        ),
        topLeft = Offset(cx - ringW * 0.5f, cy - ringH * 0.5f),
        size = Size(ringW, ringH),
        style = Stroke(width = strokeW)
    )

    // Delicate stone / setting on top of the ring
    val stoneCenter = Offset(cx, cy - ringH * 0.50f)
    val stoneRadius = (minOf(w, h) * 0.075f).coerceAtLeast(3.0f)
    drawCircle(
        color = Color(0xFFFFF4D6),
        radius = stoneRadius,
        center = stoneCenter
    )
    drawCircle(
        color = AmberLantern.copy(alpha = 0.85f),
        radius = stoneRadius * 1.15f,
        center = stoneCenter,
        style = Stroke(width = (strokeW * 0.22f).coerceAtLeast(1.2f))
    )

    // Sparkling star glint
    val glintX = cx - ringW * 0.28f
    val glintY = cy - ringH * 0.38f
    val glintLen = minOf(w, h) * 0.11f * (0.65f + 0.35f * glowPulse)
    drawLine(
        color = Color(0xFFFFF8E6).copy(alpha = 0.85f * glowPulse),
        start = Offset(glintX - glintLen, glintY),
        end = Offset(glintX + glintLen, glintY),
        strokeWidth = (strokeW * 0.24f).coerceAtLeast(1.4f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFFFF8E6).copy(alpha = 0.85f * glowPulse),
        start = Offset(glintX, glintY - glintLen),
        end = Offset(glintX, glintY + glintLen),
        strokeWidth = (strokeW * 0.24f).coerceAtLeast(1.4f),
        cap = StrokeCap.Round
    )
}
