package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.model.TrayPiece
import com.example.ui.theme.MochiBoardFrame
import com.example.ui.theme.MochiCardSurface
import com.example.ui.theme.MochiCellBorder
import com.example.ui.theme.MochiHairline
import com.example.ui.theme.MochiLavenderGlow
import kotlin.math.min

/**
 * Khay chứa 3 khối mochi chờ ở dưới màn hình. Người chơi chạm và kéo trực tiếp từng khối lên lưới.
 */
@Composable
fun BlockTray(
    tray: List<TrayPiece?>,
    placeableIndices: Set<Int>,
    draggingTrayIndex: Int?,
    isInteractionEnabled: Boolean,
    onDragStart: (trayIndex: Int, fingerInRoot: Offset) -> Unit,
    onDragMove: (fingerInRoot: Offset) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trayShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(118.dp)
            .shadow(
                elevation = 12.dp,
                shape = trayShape,
                ambientColor = Color.Black.copy(alpha = 0.45f),
                spotColor = MochiLavenderGlow.copy(alpha = 0.20f)
            )
            .clip(trayShape)
            .background(MochiCardSurface.copy(alpha = 0.94f))
            .border(
                width = 1.2.dp,
                color = MochiHairline,
                shape = trayShape
            )
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag("block_tray")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tray.forEachIndexed { index, piece ->
                TraySlot(
                    trayIndex = index,
                    piece = piece,
                    isPlaceable = index in placeableIndices,
                    isBeingDragged = draggingTrayIndex == index,
                    isInteractionEnabled = isInteractionEnabled,
                    onDragStart = onDragStart,
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun TraySlot(
    trayIndex: Int,
    piece: TrayPiece?,
    isPlaceable: Boolean,
    isBeingDragged: Boolean,
    isInteractionEnabled: Boolean,
    onDragStart: (trayIndex: Int, fingerInRoot: Offset) -> Unit,
    onDragMove: (fingerInRoot: Offset) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    var slotOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val latestOrigin by rememberUpdatedState(slotOriginInRoot)
    val latestEnabled by rememberUpdatedState(isInteractionEnabled && piece != null)
    val latestOnDragStart by rememberUpdatedState(onDragStart)
    val latestOnDragMove by rememberUpdatedState(onDragMove)
    val latestOnDragEnd by rememberUpdatedState(onDragEnd)

    val cdText = when {
        piece == null -> ""
        isPlaceable -> stringResource(R.string.cd_tray_block, trayIndex + 1, piece.shape.nameVi)
        else -> stringResource(R.string.cd_tray_block_unplaceable, trayIndex + 1)
    }

    val slotShape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .clip(slotShape)
            .background(
                color = if (piece != null && !isBeingDragged) {
                    MochiBoardFrame.copy(alpha = 0.72f)
                } else {
                    MochiBoardFrame.copy(alpha = 0.36f)
                }
            )
            .border(
                width = 1.dp,
                color = if (piece != null && isPlaceable && !isBeingDragged) {
                    MochiCellBorder.copy(alpha = 0.72f)
                } else {
                    Color.Transparent
                },
                shape = slotShape
            )
            .onGloballyPositioned { coords ->
                slotOriginInRoot = coords.positionInRoot()
            }
            .pointerInput(piece?.instanceId) {
                if (piece == null) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!latestEnabled) return@awaitEachGesture
                    down.consume()
                    val pointerId = down.id
                    latestOnDragStart(trayIndex, latestOrigin + down.position)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId }
                            ?: event.changes.firstOrNull()
                        if (change == null || !change.pressed) {
                            latestOnDragEnd()
                            break
                        }
                        change.consume()
                        latestOnDragMove(latestOrigin + change.position)
                    }
                }
            }
            .semantics {
                if (cdText.isNotEmpty()) {
                    contentDescription = cdText
                }
            }
            .testTag("tray_slot_$trayIndex"),
        contentAlignment = Alignment.Center
    ) {
        if (piece != null && !isBeingDragged) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                val maxDimension = maxOf(piece.shape.rows, piece.shape.cols).coerceAtLeast(1)
                val maxCellStep = min(size.width / maxDimension, size.height / maxDimension)
                val cellStep = min(maxCellStep, size.minDimension / 3.4f)
                val gap = (cellStep * 0.11f).coerceIn(1.5f, 3.8f)
                val tileSize = (cellStep - gap).coerceAtLeast(2f)

                val totalW = piece.shape.cols * cellStep
                val totalH = piece.shape.rows * cellStep
                val startX = (size.width - totalW) * 0.5f + gap * 0.5f
                val startY = (size.height - totalH) * 0.5f + gap * 0.5f

                val tileAlpha = if (isPlaceable) 1f else 0.30f
                for (cell in piece.shape.cells) {
                    drawMochiBlockTile(
                        topLeft = Offset(
                            x = startX + cell.col * cellStep,
                            y = startY + cell.row * cellStep
                        ),
                        tileSize = tileSize,
                        color = piece.color,
                        alpha = tileAlpha,
                        scale = 1f,
                        highlightGlow = false
                    )
                }
            }
        }
    }
}

/**
 * Lớp phủ vẽ khối mochi đang được kéo lơ lửng phía trên ngón tay người chơi theo đúng kích thước ô lưới.
 */
@Composable
fun FloatingDraggedPieceOverlay(
    piece: TrayPiece,
    floatingTopLeftInRoot: Offset,
    cellStepPx: Float,
    modifier: Modifier = Modifier
) {
    if (cellStepPx <= 0f) return
    Canvas(modifier = modifier.fillMaxSize()) {
        val gap = (cellStepPx * 0.10f).coerceIn(2.5f, 6f)
        val tileSize = (cellStepPx - gap).coerceAtLeast(4f)
        val halfGap = gap * 0.5f

        for (cell in piece.shape.cells) {
            val cellX = floatingTopLeftInRoot.x + cell.col * cellStepPx + halfGap
            val cellY = floatingTopLeftInRoot.y + cell.row * cellStepPx + halfGap

            // Bóng mềm phía dưới tạo cảm giác đang nhấc bánh mochi lên khỏi mặt lưới
            drawMochiBlockTile(
                topLeft = Offset(cellX, cellY + 10f),
                tileSize = tileSize,
                color = piece.color,
                alpha = 0.22f,
                scale = 0.98f,
                highlightGlow = false
            )
            // Viên khối mochi chính căng mềm, nổi bật
            drawMochiBlockTile(
                topLeft = Offset(cellX, cellY),
                tileSize = tileSize,
                color = piece.color,
                alpha = 0.98f,
                scale = 1.04f,
                highlightGlow = true
            )
        }
    }
}
