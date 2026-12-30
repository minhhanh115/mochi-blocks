package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.logic.GameEngine
import com.example.game.model.BlockColor
import com.example.game.model.ClearingCell
import com.example.game.model.GridCell
import com.example.game.model.PlacementPreview
import com.example.ui.theme.MochiBoardFrame
import com.example.ui.theme.MochiButterAccent
import com.example.ui.theme.MochiCellBorder
import com.example.ui.theme.MochiCellEmpty
import com.example.ui.theme.MochiLavenderGlow
import com.example.ui.theme.MochiMintGlow
import com.example.ui.theme.MochiPinkGlow
import com.example.ui.theme.MochiWarningCoral
import com.example.ui.theme.toPalette

/**
 * Thông tin vị trí và kích thước thực tế của vùng lưới 8x8 trong hệ tọa độ gốc màn hình.
 */
data class GridBounds(
    val originInRoot: Offset = Offset.Zero,
    val sizePx: Float = 0f
) {
    val cellStepPx: Float get() = if (sizePx > 0f) sizePx / GameEngine.BOARD_SIZE else 0f
    val isReady: Boolean get() = sizePx > 0f
}

/**
 * Lưới xếp khối 8x8 nền tối dịu mắt giúp các khối mochi pastel nổi bật, hỗ trợ bóng xem trước,
 * làm sáng hàng/cột sắp xóa và hiệu ứng mờ dần khi xóa hàng/cột.
 */
@Composable
fun GameBoardCanvas(
    board: List<List<BlockColor?>>,
    clearingCells: List<ClearingCell>,
    preview: PlacementPreview?,
    previewColor: BlockColor?,
    onGridBoundsChanged: (GridBounds) -> Unit,
    modifier: Modifier = Modifier
) {
    val boardDescription = stringResource(R.string.cd_board_grid)
    val clearAlpha = remember { Animatable(1f) }
    val clearingMap = remember(clearingCells) {
        clearingCells.associateBy { GridCell(it.row, it.col) }
    }

    LaunchedEffect(clearingCells) {
        if (clearingCells.isNotEmpty()) {
            clearAlpha.snapTo(1f)
            clearAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        } else {
            clearAlpha.snapTo(1f)
        }
    }

    val boardShape = RoundedCornerShape(26.dp)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(
                elevation = 18.dp,
                shape = boardShape,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = MochiLavenderGlow.copy(alpha = 0.25f)
            )
            .clip(boardShape)
            .background(MochiBoardFrame)
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        MochiPinkGlow.copy(alpha = 0.42f),
                        MochiCellBorder.copy(alpha = 0.85f),
                        MochiMintGlow.copy(alpha = 0.42f)
                    )
                ),
                shape = boardShape
            )
            .padding(10.dp)
            .semantics { contentDescription = boardDescription }
            .testTag("game_board_8x8")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    val widthPx = coords.size.width.toFloat()
                    if (widthPx > 0f) {
                        onGridBoundsChanged(
                            GridBounds(
                                originInRoot = coords.positionInRoot(),
                                sizePx = widthPx
                            )
                        )
                    }
                }
        ) {
            val gridCount = GameEngine.BOARD_SIZE
            val cellStep = size.minDimension / gridCount
            val cellGap = (cellStep * 0.10f).coerceIn(2.5f, 6f)
            val tileSize = (cellStep - cellGap).coerceAtLeast(1f)
            val halfGap = cellGap * 0.5f
            val emptyCorner = tileSize * 0.30f

            val fadeValue = clearAlpha.value
            val validPreview = preview?.takeIf { it.isValid }
            val previewClearRows = validPreview?.previewClearRows ?: emptySet()
            val previewClearCols = validPreview?.previewClearCols ?: emptySet()

            // 1. Vẽ nền 64 ô trống tối mịn bo tròn mềm
            for (r in 0 until gridCount) {
                for (c in 0 until gridCount) {
                    val topLeft = Offset(c * cellStep + halfGap, r * cellStep + halfGap)
                    val isAnticipatedClear = r in previewClearRows || c in previewClearCols

                    drawRoundRect(
                        color = if (isAnticipatedClear) {
                            MochiButterAccent.copy(alpha = 0.22f)
                        } else {
                            MochiCellEmpty
                        },
                        topLeft = topLeft,
                        size = Size(tileSize, tileSize),
                        cornerRadius = CornerRadius(emptyCorner, emptyCorner)
                    )
                    drawRoundRect(
                        color = if (isAnticipatedClear) {
                            MochiButterAccent.copy(alpha = 0.65f)
                        } else {
                            MochiCellBorder.copy(alpha = 0.65f)
                        },
                        topLeft = topLeft,
                        size = Size(tileSize, tileSize),
                        cornerRadius = CornerRadius(emptyCorner, emptyCorner),
                        style = Stroke(width = if (isAnticipatedClear) 1.6f else 1f)
                    )
                }
            }

            // 2. Vẽ các viên khối mochi đã đặt (hoặc đang chạy hiệu ứng mờ dần khi xóa)
            for (r in 0 until gridCount) {
                for (c in 0 until gridCount) {
                    val cellKey = GridCell(r, c)
                    val clearingCell = clearingMap[cellKey]
                    val topLeft = Offset(c * cellStep + halfGap, r * cellStep + halfGap)

                    if (clearingCell != null) {
                        val scale = 0.70f + 0.30f * fadeValue
                        drawMochiBlockTile(
                            topLeft = topLeft,
                            tileSize = tileSize,
                            color = clearingCell.color,
                            alpha = fadeValue,
                            scale = scale,
                            highlightGlow = true
                        )
                        val flashAlpha = (fadeValue * fadeValue * 0.48f).coerceIn(0f, 0.48f)
                        if (flashAlpha > 0.02f) {
                            drawRoundRect(
                                color = Color.White.copy(alpha = flashAlpha),
                                topLeft = topLeft,
                                size = Size(tileSize, tileSize),
                                cornerRadius = CornerRadius(emptyCorner, emptyCorner)
                            )
                        }
                    } else {
                        val cellColor = board.getOrNull(r)?.getOrNull(c)
                        if (cellColor != null) {
                            val willClear = r in previewClearRows || c in previewClearCols
                            drawMochiBlockTile(
                                topLeft = topLeft,
                                tileSize = tileSize,
                                color = cellColor,
                                alpha = 1f,
                                scale = 1f,
                                highlightGlow = willClear
                            )
                        }
                    }
                }
            }

            // 3. Vẽ bóng xem trước vị trí đặt khối khi người chơi đang kéo qua lưới
            if (preview != null && previewColor != null) {
                val palette = previewColor.toPalette()
                if (preview.isValid) {
                    for (cell in preview.occupiedCells) {
                        val topLeft = Offset(cell.col * cellStep + halfGap, cell.row * cellStep + halfGap)
                        drawMochiBlockTile(
                            topLeft = topLeft,
                            tileSize = tileSize,
                            color = previewColor,
                            alpha = 0.44f,
                            scale = 0.96f,
                            highlightGlow = previewClearRows.isNotEmpty() || previewClearCols.isNotEmpty()
                        )
                        drawRoundRect(
                            color = palette.highlight.copy(alpha = 0.85f),
                            topLeft = topLeft,
                            size = Size(tileSize, tileSize),
                            cornerRadius = CornerRadius(emptyCorner, emptyCorner),
                            style = Stroke(width = 2f)
                        )
                    }
                } else {
                    for (cell in preview.occupiedCells) {
                        val topLeft = Offset(cell.col * cellStep + halfGap, cell.row * cellStep + halfGap)
                        drawRoundRect(
                            color = MochiWarningCoral.copy(alpha = 0.18f),
                            topLeft = topLeft,
                            size = Size(tileSize, tileSize),
                            cornerRadius = CornerRadius(emptyCorner, emptyCorner)
                        )
                        drawRoundRect(
                            color = MochiWarningCoral.copy(alpha = 0.55f),
                            topLeft = topLeft,
                            size = Size(tileSize, tileSize),
                            cornerRadius = CornerRadius(emptyCorner, emptyCorner),
                            style = Stroke(width = 1.5f)
                        )
                    }
                }
            }
        }
    }
}
