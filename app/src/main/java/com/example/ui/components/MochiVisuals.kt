package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.model.BlockColor
import com.example.ui.theme.MochiBerryAccent
import com.example.ui.theme.MochiButterDeep
import com.example.ui.theme.MochiButterGlow
import com.example.ui.theme.MochiButterLight
import com.example.ui.theme.MochiButterMain
import com.example.ui.theme.MochiDarkBottom
import com.example.ui.theme.MochiDarkMid
import com.example.ui.theme.MochiDarkTop
import com.example.ui.theme.MochiFaceInk
import com.example.ui.theme.MochiLavenderGlow
import com.example.ui.theme.MochiLavenderMain
import com.example.ui.theme.MochiMintDeep
import com.example.ui.theme.MochiMintGlow
import com.example.ui.theme.MochiMintLight
import com.example.ui.theme.MochiMintMain
import com.example.ui.theme.MochiPinkDeep
import com.example.ui.theme.MochiPinkGlow
import com.example.ui.theme.MochiPinkLight
import com.example.ui.theme.MochiPinkMain
import com.example.ui.theme.toPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Nền tối êm dịu phong cách pastel ban đêm với quầng sáng pastel mềm mại và các ngôi sao nhỏ lấp lánh.
 */
@Composable
fun MochiPastelBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "mochi_float")
    val floatPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "float_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    MochiDarkTop,
                    MochiDarkMid,
                    MochiDarkBottom
                )
            )
        )

        val bobY = sin(floatPhase) * 8f
        val bobYAlt = sin(floatPhase + 2.1f) * 7f

        drawSoftPastelGlow(
            center = Offset(size.width * 0.12f, size.height * 0.10f + bobY),
            radius = size.width * 0.44f,
            color = MochiPinkGlow.copy(alpha = 0.12f)
        )
        drawSoftPastelGlow(
            center = Offset(size.width * 0.90f, size.height * 0.16f + bobYAlt),
            radius = size.width * 0.40f,
            color = MochiMintGlow.copy(alpha = 0.10f)
        )
        drawSoftPastelGlow(
            center = Offset(size.width * 0.08f, size.height * 0.86f + bobYAlt),
            radius = size.width * 0.42f,
            color = MochiLavenderGlow.copy(alpha = 0.12f)
        )
        drawSoftPastelGlow(
            center = Offset(size.width * 0.88f, size.height * 0.90f + bobY),
            radius = size.width * 0.40f,
            color = MochiButterGlow.copy(alpha = 0.09f)
        )

        val pastelStars = listOf(
            Triple(0.16f, 0.22f, MochiPinkGlow.copy(alpha = 0.30f)),
            Triple(0.84f, 0.28f, MochiMintGlow.copy(alpha = 0.28f)),
            Triple(0.92f, 0.68f, MochiLavenderGlow.copy(alpha = 0.32f)),
            Triple(0.10f, 0.66f, MochiButterGlow.copy(alpha = 0.30f)),
            Triple(0.24f, 0.94f, MochiPinkGlow.copy(alpha = 0.25f)),
            Triple(0.76f, 0.93f, MochiMintGlow.copy(alpha = 0.25f))
        )
        for ((rx, ry, color) in pastelStars) {
            drawCircle(
                color = color,
                radius = 4f,
                center = Offset(size.width * rx, size.height * ry)
            )
        }

        drawMiniSparkle(
            center = Offset(size.width * 0.86f, size.height * 0.08f),
            radius = 6.5f,
            color = MochiButterGlow.copy(alpha = 0.42f)
        )
        drawMiniSparkle(
            center = Offset(size.width * 0.14f, size.height * 0.74f),
            radius = 5.5f,
            color = MochiPinkGlow.copy(alpha = 0.38f)
        )
    }
}

private fun DrawScope.drawSoftPastelGlow(
    center: Offset,
    radius: Float,
    color: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawMiniSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path = path, color = color)
}

/**
 * Biểu tượng khối mochi hồng mặt cười dễ thương, bo tròn mềm, dùng trên thanh tiêu đề và hướng dẫn.
 */
@Composable
fun MochiMascotEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.08f
        val bodyW = w - pad * 2f
        val bodyH = h - pad * 2f
        val corner = bodyW * 0.36f

        drawRoundRect(
            color = MochiPinkDeep.copy(alpha = 0.92f),
            topLeft = Offset(pad, pad + bodyH * 0.06f),
            size = Size(bodyW, bodyH * 0.94f),
            cornerRadius = CornerRadius(corner, corner)
        )

        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(MochiPinkLight, MochiPinkMain, MochiPinkDeep.copy(alpha = 0.88f)),
                startY = pad,
                endY = pad + bodyH
            ),
            topLeft = Offset(pad, pad),
            size = Size(bodyW, bodyH * 0.92f),
            cornerRadius = CornerRadius(corner, corner)
        )

        drawOval(
            color = Color.White.copy(alpha = 0.65f),
            topLeft = Offset(pad + bodyW * 0.16f, pad + bodyH * 0.12f),
            size = Size(bodyW * 0.34f, bodyH * 0.16f)
        )

        val eyeY = pad + bodyH * 0.52f
        val eyeRadius = bodyW * 0.065f
        drawCircle(color = MochiFaceInk, radius = eyeRadius, center = Offset(pad + bodyW * 0.34f, eyeY))
        drawCircle(color = MochiFaceInk, radius = eyeRadius, center = Offset(pad + bodyW * 0.66f, eyeY))
        drawCircle(color = Color.White, radius = eyeRadius * 0.36f, center = Offset(pad + bodyW * 0.32f, eyeY - eyeRadius * 0.32f))
        drawCircle(color = Color.White, radius = eyeRadius * 0.36f, center = Offset(pad + bodyW * 0.64f, eyeY - eyeRadius * 0.32f))

        val blushY = pad + bodyH * 0.60f
        drawOval(
            color = MochiBerryAccent.copy(alpha = 0.58f),
            topLeft = Offset(pad + bodyW * 0.16f, blushY),
            size = Size(bodyW * 0.16f, bodyH * 0.10f)
        )
        drawOval(
            color = MochiBerryAccent.copy(alpha = 0.58f),
            topLeft = Offset(pad + bodyW * 0.68f, blushY),
            size = Size(bodyW * 0.16f, bodyH * 0.10f)
        )

        val smilePath = Path().apply {
            moveTo(pad + bodyW * 0.43f, pad + bodyH * 0.58f)
            quadraticTo(pad + bodyW * 0.50f, pad + bodyH * 0.67f, pad + bodyW * 0.57f, pad + bodyH * 0.58f)
        }
        drawPath(
            path = smilePath,
            color = MochiFaceInk,
            style = Stroke(width = (bodyW * 0.056f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Icon nhỏ phong cách mochi cho "Điểm hiện tại": ngôi sao mochi hồng-bạc hà bo tròn mềm mại.
 */
@Composable
fun MochiScoreIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.52f
        val outerR = size.minDimension * 0.46f
        val innerR = outerR * 0.56f

        val starPath = Path()
        val points = 5
        for (i in 0 until points * 2) {
            val radius = if (i % 2 == 0) outerR else innerR
            val angle = (-90.0 + i * (360.0 / (points * 2))) * (PI / 180.0)
            val px = cx + (radius * cos(angle)).toFloat()
            val py = cy + (radius * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()

        // Viền bo tròn dày làm cánh sao mềm phồng như bánh mochi
        drawPath(
            path = starPath,
            color = MochiPinkDeep,
            style = Stroke(width = size.minDimension * 0.16f, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )
        drawPath(
            path = starPath,
            brush = Brush.verticalGradient(
                colors = listOf(MochiPinkLight, MochiPinkMain, MochiPinkDeep.copy(alpha = 0.9f)),
                startY = cy - outerR,
                endY = cy + outerR
            )
        )
        drawPath(
            path = starPath,
            color = MochiPinkMain,
            style = Stroke(width = size.minDimension * 0.10f, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        // Vệt sáng kẹo mềm trên ngôi sao
        drawCircle(
            color = Color.White.copy(alpha = 0.72f),
            radius = size.minDimension * 0.09f,
            center = Offset(cx - outerR * 0.18f, cy - outerR * 0.22f)
        )
    }
}

/**
 * Icon nhỏ phong cách mochi cho "Điểm cao nhất": vương miện vàng bơ bo tròn mềm có chấm ngọc pastel.
 */
@Composable
fun MochiCrownIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val crownPath = Path().apply {
            moveTo(w * 0.16f, h * 0.76f)
            lineTo(w * 0.12f, h * 0.34f)
            lineTo(w * 0.34f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.20f)
            lineTo(w * 0.66f, h * 0.50f)
            lineTo(w * 0.88f, h * 0.34f)
            lineTo(w * 0.84f, h * 0.76f)
            close()
        }

        // Đế bo tròn mềm
        drawPath(
            path = crownPath,
            color = MochiButterDeep,
            style = Stroke(width = size.minDimension * 0.14f, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )
        drawPath(
            path = crownPath,
            brush = Brush.verticalGradient(
                colors = listOf(MochiButterLight, MochiButterMain, MochiButterDeep),
                startY = h * 0.18f,
                endY = h * 0.82f
            )
        )
        drawPath(
            path = crownPath,
            color = MochiButterMain,
            style = Stroke(width = size.minDimension * 0.07f, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        // Ba hạt ngọc pastel nhỏ trên đỉnh vương miện
        val gemR = size.minDimension * 0.085f
        drawCircle(color = MochiPinkMain, radius = gemR, center = Offset(w * 0.12f, h * 0.30f))
        drawCircle(color = MochiMintMain, radius = gemR * 1.15f, center = Offset(w * 0.50f, h * 0.18f))
        drawCircle(color = MochiLavenderMain, radius = gemR, center = Offset(w * 0.88f, h * 0.30f))

        // Đai sáng dưới chân vương miện
        drawRoundRect(
            color = MochiButterLight.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.18f, h * 0.70f),
            size = Size(w * 0.64f, h * 0.12f),
            cornerRadius = CornerRadius(h * 0.06f, h * 0.06f)
        )
    }
}

/**
 * Icon khối mochi hồng dễ thương biểu cảm "hết nước đi" (mắt nhắm chữ > < dễ thương và giọt mồ hôi xanh bạc hà)
 * dùng trong hộp thoại thua.
 */
@Composable
fun MochiGameOverEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = w * 0.08f
        val bodyW = w - pad * 2f
        val bodyH = h - pad * 2f
        val corner = bodyW * 0.36f

        // Đế bánh mochi
        drawRoundRect(
            color = MochiPinkDeep.copy(alpha = 0.92f),
            topLeft = Offset(pad, pad + bodyH * 0.07f),
            size = Size(bodyW, bodyH * 0.93f),
            cornerRadius = CornerRadius(corner, corner)
        )
        // Thân bánh mochi hồng phấn mềm
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(MochiPinkLight, MochiPinkMain, MochiPinkDeep.copy(alpha = 0.90f)),
                startY = pad,
                endY = pad + bodyH
            ),
            topLeft = Offset(pad, pad),
            size = Size(bodyW, bodyH * 0.91f),
            cornerRadius = CornerRadius(corner, corner)
        )
        // Vệt bóng kem mềm
        drawOval(
            color = Color.White.copy(alpha = 0.62f),
            topLeft = Offset(pad + bodyW * 0.16f, pad + bodyH * 0.11f),
            size = Size(bodyW * 0.32f, bodyH * 0.15f)
        )

        val strokeW = (bodyW * 0.055f).coerceAtLeast(2f)
        val eyeY = pad + bodyH * 0.49f

        // Mắt trái biểu cảm ">"
        val leftEye = Path().apply {
            moveTo(pad + bodyW * 0.27f, eyeY - bodyH * 0.06f)
            lineTo(pad + bodyW * 0.38f, eyeY)
            lineTo(pad + bodyW * 0.27f, eyeY + bodyH * 0.06f)
        }
        drawPath(
            path = leftEye,
            color = MochiFaceInk,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Mắt phải biểu cảm "<"
        val rightEye = Path().apply {
            moveTo(pad + bodyW * 0.73f, eyeY - bodyH * 0.06f)
            lineTo(pad + bodyW * 0.62f, eyeY)
            lineTo(pad + bodyW * 0.73f, eyeY + bodyH * 0.06f)
        }
        drawPath(
            path = rightEye,
            color = MochiFaceInk,
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Má hồng phấn
        val blushY = pad + bodyH * 0.59f
        drawOval(
            color = MochiBerryAccent.copy(alpha = 0.55f),
            topLeft = Offset(pad + bodyW * 0.16f, blushY),
            size = Size(bodyW * 0.16f, bodyH * 0.10f)
        )
        drawOval(
            color = MochiBerryAccent.copy(alpha = 0.55f),
            topLeft = Offset(pad + bodyW * 0.68f, blushY),
            size = Size(bodyW * 0.16f, bodyH * 0.10f)
        )

        // Miệng nhỏ hơi mếu dễ thương
        val mouthPath = Path().apply {
            moveTo(pad + bodyW * 0.43f, pad + bodyH * 0.64f)
            quadraticTo(pad + bodyW * 0.50f, pad + bodyH * 0.57f, pad + bodyW * 0.57f, pad + bodyH * 0.64f)
        }
        drawPath(
            path = mouthPath,
            color = MochiFaceInk,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        // Giọt mồ hôi xanh bạc hà đáng yêu ở góc trên phải
        val dropCx = pad + bodyW * 0.84f
        val dropTopY = pad + bodyH * 0.12f
        val dropH = bodyH * 0.21f
        val dropW = bodyW * 0.13f
        val dropPath = Path().apply {
            moveTo(dropCx, dropTopY)
            cubicTo(
                dropCx + dropW * 0.9f, dropTopY + dropH * 0.55f,
                dropCx + dropW * 0.7f, dropTopY + dropH,
                dropCx, dropTopY + dropH
            )
            cubicTo(
                dropCx - dropW * 0.7f, dropTopY + dropH,
                dropCx - dropW * 0.9f, dropTopY + dropH * 0.55f,
                dropCx, dropTopY
            )
            close()
        }
        drawPath(
            path = dropPath,
            brush = Brush.verticalGradient(
                colors = listOf(MochiMintLight, MochiMintMain, MochiMintDeep),
                startY = dropTopY,
                endY = dropTopY + dropH
            )
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = dropW * 0.18f,
            center = Offset(dropCx - dropW * 0.16f, dropTopY + dropH * 0.62f)
        )
    }
}

/**
 * Icon nhỏ phong cách mochi bo tròn dày cho nút "Chơi lại": mũi tên xoay tròn mềm mại.
 */
@Composable
fun MochiReplayIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = (size.minDimension * 0.17f).coerceAtLeast(2.4f)
        val inset = strokeWidth * 1.05f
        val arcRect = Rect(
            left = inset,
            top = inset,
            right = size.width - inset,
            bottom = size.height - inset
        )

        // Vòng cung xoay bo đầu tròn dày như nét vẽ pastel kawaii
        drawArc(
            color = tint,
            startAngle = -50f,
            sweepAngle = 278f,
            useCenter = false,
            topLeft = arcRect.topLeft,
            size = arcRect.size,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Đầu mũi tên bo tròn mềm ở góc trên phải
        val tipX = size.width * 0.79f
        val tipY = size.height * 0.30f
        val arrowLen = size.minDimension * 0.24f
        val arrowPath = Path().apply {
            moveTo(tipX - arrowLen * 0.85f, tipY + arrowLen * 0.10f)
            lineTo(tipX, tipY)
            lineTo(tipX - arrowLen * 0.08f, tipY - arrowLen * 0.85f)
        }
        drawPath(
            path = arrowPath,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Vẽ một viên khối mochi pastel bo tròn mềm mại, có đệm bóng phía dưới và vệt sáng marshmallow trên mặt.
 */
fun DrawScope.drawMochiBlockTile(
    topLeft: Offset,
    tileSize: Float,
    color: BlockColor,
    alpha: Float = 1f,
    scale: Float = 1f,
    highlightGlow: Boolean = false
) {
    if (tileSize <= 0f || alpha <= 0.01f) return
    val palette = color.toPalette()
    val scaledSize = tileSize * scale
    val offsetDelta = (tileSize - scaledSize) * 0.5f
    val x = topLeft.x + offsetDelta
    val y = topLeft.y + offsetDelta
    val corner = scaledSize * 0.32f

    if (highlightGlow) {
        drawRoundRect(
            color = palette.glow.copy(alpha = 0.45f * alpha),
            topLeft = Offset(x - 3f, y - 3f),
            size = Size(scaledSize + 6f, scaledSize + 6f),
            cornerRadius = CornerRadius(corner + 3f, corner + 3f)
        )
    }

    drawRoundRect(
        color = palette.deep.copy(alpha = 0.96f * alpha),
        topLeft = Offset(x, y + scaledSize * 0.02f),
        size = Size(scaledSize, scaledSize * 0.98f),
        cornerRadius = CornerRadius(corner, corner)
    )

    val inset = scaledSize * 0.045f
    val bottomCushion = scaledSize * 0.11f
    val bodyW = (scaledSize - inset * 2f).coerceAtLeast(1f)
    val bodyH = (scaledSize - inset - bottomCushion).coerceAtLeast(1f)
    val innerCorner = (corner * 0.86f).coerceAtLeast(2f)

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.highlight.copy(alpha = 0.95f * alpha),
                palette.main.copy(alpha = alpha),
                palette.main.copy(alpha = 0.96f * alpha)
            ),
            startY = y + inset,
            endY = y + inset + bodyH
        ),
        topLeft = Offset(x + inset, y + inset * 0.75f),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(innerCorner, innerCorner)
    )

    val pillW = bodyW * 0.44f
    val pillH = bodyH * 0.20f
    drawOval(
        color = Color.White.copy(alpha = 0.54f * alpha),
        topLeft = Offset(x + inset + bodyW * 0.14f, y + inset + bodyH * 0.10f),
        size = Size(pillW, pillH)
    )

    drawCircle(
        color = Color.White.copy(alpha = 0.48f * alpha),
        radius = (bodyW * 0.045f).coerceAtLeast(1f),
        center = Offset(x + inset + bodyW * 0.67f, y + inset + bodyH * 0.20f)
    )

    drawRoundRect(
        color = Color.White.copy(alpha = 0.36f * alpha),
        topLeft = Offset(x + 0.8f, y + 0.8f),
        size = Size(scaledSize - 1.6f, scaledSize - 1.6f),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 1.1f)
    )
}

private data class ConfettiPiece(
    val xFraction: Float,
    val startOffset: Float,
    val speed: Float,
    val swayAmplitude: Float,
    val swayPhase: Float,
    val sizeDp: Float,
    val shapeKind: Int,
    val color: Color
)

/**
 * Hiệu ứng pháo giấy pastel rơi lấp lánh toàn màn hình cho giao diện chúc mừng mốc điểm.
 */
@Composable
fun MochiConfettiCanvas(modifier: Modifier = Modifier) {
    val confettiPieces = remember {
        val colors = listOf(
            MochiPinkMain,
            MochiMintMain,
            MochiLavenderMain,
            MochiButterMain,
            MochiPinkLight,
            MochiMintLight,
            MochiButterLight
        )
        List(44) { index ->
            val seed = (index * 37 + 13) % 100
            val seed2 = (index * 53 + 29) % 100
            ConfettiPiece(
                xFraction = (index + 0.5f) / 44f,
                startOffset = seed / 100f,
                speed = 0.65f + (seed2 % 55) / 100f,
                swayAmplitude = 14f + (seed % 24),
                swayPhase = (index * 0.7f),
                sizeDp = 7f + (seed2 % 7),
                shapeKind = index % 3,
                color = colors[index % colors.size]
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "mochi_confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        for (piece in confettiPieces) {
            val cycleY = (piece.startOffset + progress * piece.speed) % 1f
            val y = -30f + cycleY * (h + 60f)
            val sway = sin((progress * 2.0 * PI * 2.0) + piece.swayPhase).toFloat() * piece.swayAmplitude
            val x = (piece.xFraction * w + sway).coerceIn(0f, w)
            val s = piece.sizeDp * density
            val alpha = when {
                cycleY < 0.08f -> cycleY / 0.08f
                cycleY > 0.88f -> ((1f - cycleY) / 0.12f).coerceIn(0f, 1f)
                else -> 0.92f
            }

            when (piece.shapeKind) {
                0 -> {
                    // Mảnh pháo giấy bo tròn dạng thanh pastel nghiêng nhẹ
                    drawRoundRect(
                        color = piece.color.copy(alpha = alpha),
                        topLeft = Offset(x - s * 0.65f, y - s * 0.35f),
                        size = Size(s * 1.3f, s * 0.7f),
                        cornerRadius = CornerRadius(s * 0.3f, s * 0.3f)
                    )
                }
                1 -> {
                    // Viên kẹo mochi chấm tròn pastel
                    drawCircle(
                        color = piece.color.copy(alpha = alpha),
                        radius = s * 0.44f,
                        center = Offset(x, y)
                    )
                }
                else -> {
                    // Ngôi sao 4 cánh lấp lánh
                    drawMiniSparkle(
                        center = Offset(x, y),
                        radius = s * 0.65f,
                        color = piece.color.copy(alpha = alpha)
                    )
                }
            }
        }
    }
}

