package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.GameViewModel
import com.example.game.logic.GameEngine
import com.example.game.model.GameMode
import com.example.game.model.PlacementPreview
import com.example.game.model.ScoreFeedback
import com.example.game.model.TrayPiece
import com.example.ui.components.BlockTray
import com.example.ui.components.FloatingDraggedPieceOverlay
import com.example.ui.components.GameBoardCanvas
import com.example.ui.components.GameOverDialog
import com.example.ui.components.GameRulesDialog
import com.example.ui.components.GridBounds
import com.example.ui.components.LeaveGameConfirmDialog
import com.example.ui.components.MochiCrownIcon
import com.example.ui.components.MochiMilestoneCelebrationDialog
import com.example.ui.components.MochiPastelBackground
import com.example.ui.components.MochiReplayIcon
import com.example.ui.components.MochiScoreIcon
import com.example.ui.components.RestartConfirmDialog
import com.example.ui.theme.MochiBerryAccent
import com.example.ui.theme.MochiBerryBright
import com.example.ui.theme.MochiButterAccent
import com.example.ui.theme.MochiCardSurface
import com.example.ui.theme.MochiCardTinted
import com.example.ui.theme.MochiHairline
import com.example.ui.theme.MochiMintAccent
import com.example.ui.theme.MochiMutedText
import com.example.ui.theme.MochiPrimaryText
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

private data class ActiveDragState(
    val trayIndex: Int,
    val piece: TrayPiece,
    val fingerInRoot: Offset
)

/**
 * Màn hình chơi chính gọn gàng với nhãn ngắn, giao diện chúc mừng mốc điểm mochi và nút "?" cho hướng dẫn chi tiết.
 */
@Composable
fun MochiBlocksScreen(
    viewModel: GameViewModel,
    activeMode: GameMode,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    var gridBounds by remember { mutableStateOf(GridBounds()) }
    var activeDrag by remember { mutableStateOf<ActiveDragState?>(null) }
    var showRestartDialog by remember { mutableStateOf(false) }
    var showLeaveDialog by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var visibleFeedback by remember { mutableStateOf<ScoreFeedback?>(null) }

    val handleBackRequest: () -> Unit = {
        if (uiState.activeMilestoneCelebration != null) {
            viewModel.dismissMilestoneCelebration()
        } else if (uiState.score > 0 && !uiState.isGameOver) {
            showLeaveDialog = true
        } else {
            activeDrag = null
            viewModel.returnToModeSelection()
        }
    }

    BackHandler(onBack = handleBackRequest)

    LaunchedEffect(uiState.lastFeedback?.id) {
        val fb = uiState.lastFeedback
        if (fb != null) {
            visibleFeedback = fb
            delay(1050L)
            if (visibleFeedback?.id == fb.id) {
                visibleFeedback = null
            }
        }
    }

    val fingerLiftClearancePx = with(density) { 56.dp.toPx() }

    val floatingTopLeft: Offset? = remember(activeDrag, gridBounds, fingerLiftClearancePx) {
        val drag = activeDrag ?: return@remember null
        if (!gridBounds.isReady) return@remember null
        val cellStep = gridBounds.cellStepPx
        val pieceW = drag.piece.shape.cols * cellStep
        val pieceH = drag.piece.shape.rows * cellStep
        Offset(
            x = drag.fingerInRoot.x - pieceW * 0.5f,
            y = drag.fingerInRoot.y - fingerLiftClearancePx - pieceH
        )
    }

    val activePreview: PlacementPreview? = remember(
        activeDrag,
        floatingTopLeft,
        gridBounds,
        uiState.board,
        uiState.clearingCells
    ) {
        val drag = activeDrag ?: return@remember null
        val topLeft = floatingTopLeft ?: return@remember null
        if (!gridBounds.isReady) return@remember null

        computeSnappedPreview(
            viewModel = viewModel,
            trayIndex = drag.trayIndex,
            piece = drag.piece,
            floatingTopLeft = topLeft,
            gridBounds = gridBounds
        )
    }

    val animatedScore by animateIntAsState(
        targetValue = uiState.score,
        animationSpec = spring(stiffness = 500f),
        label = "score_counter"
    )
    val animatedHighScore by animateIntAsState(
        targetValue = uiState.highScore,
        animationSpec = spring(stiffness = 500f),
        label = "high_score_counter"
    )

    val modeName = modeDisplayName(activeMode)
    val modeColor = modeAccentColor(activeMode)
    val isBoardInteractive = !uiState.isGameOver && uiState.activeMilestoneCelebration == null

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("game_root")
    ) {
        MochiPastelBackground()

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val maxContentWidth = min(maxWidth, 460.dp)
            val reservedVerticalSpace = 300.dp
            val boardTargetSize = min(
                maxContentWidth,
                (maxHeight - reservedVerticalSpace).coerceAtLeast(220.dp)
            )

            Column(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // PHẦN TRÊN: Nút quay lại + Tiêu đề & nhãn chế độ + Thẻ Điểm & Kỷ lục
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TopHeaderBar(
                        modeName = modeName,
                        modeAccent = modeColor,
                        difficultyLevel = uiState.difficultyLevel,
                        onBackToModes = handleBackRequest,
                        onShowRules = { showRulesDialog = true },
                        onRequestRestart = {
                            if (uiState.score > 0 && !uiState.isGameOver) {
                                showRestartDialog = true
                            } else {
                                viewModel.restartGame()
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ScoreCardsRow(
                        score = animatedScore,
                        highScore = animatedHighScore,
                        activeCombo = uiState.activeComboCount,
                        isNewRecord = uiState.isNewRecord
                    )
                }

                // PHẦN GIỮA: Phản hồi điểm cộng ngắn + Lưới 8x8
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ScoreFeedbackPillSlot(feedback = visibleFeedback)

                    Spacer(modifier = Modifier.height(6.dp))

                    GameBoardCanvas(
                        board = uiState.board,
                        clearingCells = uiState.clearingCells,
                        preview = activePreview,
                        previewColor = activeDrag?.piece?.color,
                        onGridBoundsChanged = { bounds -> gridBounds = bounds },
                        modifier = Modifier.size(boardTargetSize)
                    )
                }

                // PHẦN DƯỚI: 3 khối chờ
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BlockTray(
                        tray = uiState.tray,
                        placeableIndices = uiState.placeableTrayIndices,
                        draggingTrayIndex = activeDrag?.trayIndex,
                        isInteractionEnabled = isBoardInteractive,
                        onDragStart = { index, fingerInRoot ->
                            val piece = uiState.tray.getOrNull(index)
                            if (piece != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeDrag = ActiveDragState(
                                    trayIndex = index,
                                    piece = piece,
                                    fingerInRoot = fingerInRoot
                                )
                            }
                        },
                        onDragMove = { fingerInRoot ->
                            activeDrag = activeDrag?.copy(fingerInRoot = fingerInRoot)
                        },
                        onDragEnd = {
                            val currentDrag = activeDrag
                            val dropPreview = activePreview
                            if (currentDrag != null && dropPreview != null && dropPreview.isValid) {
                                val placed = viewModel.tryPlacePiece(
                                    trayIndex = currentDrag.trayIndex,
                                    anchorRow = dropPreview.anchorRow,
                                    anchorCol = dropPreview.anchorCol
                                )
                                if (placed) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                            activeDrag = null
                        }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }

        // Lớp phủ khối mochi đang được kéo hiển thị phía trên ngón tay
        val dragging = activeDrag
        if (dragging != null && floatingTopLeft != null && gridBounds.isReady) {
            FloatingDraggedPieceOverlay(
                piece = dragging.piece,
                floatingTopLeftInRoot = floatingTopLeft,
                cellStepPx = gridBounds.cellStepPx
            )
        }

        // Giao diện chúc mừng phong cách mochi khi vượt mốc điểm (mỗi mốc chỉ hiện 1 lần trong ván)
        val celebration = uiState.activeMilestoneCelebration
        if (celebration != null && !uiState.isGameOver) {
            MochiMilestoneCelebrationDialog(
                milestoneScore = celebration.milestoneScore,
                level = celebration.level,
                modeName = modeName,
                modeAccent = modeColor,
                onContinue = { viewModel.dismissMilestoneCelebration() }
            )
        }

        // Hộp thoại kết thúc trò chơi
        if (uiState.isGameOver) {
            GameOverDialog(
                modeName = modeName,
                modeAccent = modeColor,
                score = uiState.score,
                highScore = uiState.highScore,
                isNewRecord = uiState.isNewRecord,
                onPlayAgain = {
                    activeDrag = null
                    viewModel.restartGame()
                },
                onBackToModes = {
                    activeDrag = null
                    viewModel.returnToModeSelection()
                }
            )
        }

        // Hộp thoại xác nhận chơi lại
        if (showRestartDialog) {
            RestartConfirmDialog(
                onConfirm = {
                    showRestartDialog = false
                    activeDrag = null
                    viewModel.restartGame()
                },
                onDismiss = { showRestartDialog = false }
            )
        }

        // Hộp thoại xác nhận quay lại chọn chế độ
        if (showLeaveDialog) {
            LeaveGameConfirmDialog(
                onConfirm = {
                    showLeaveDialog = false
                    activeDrag = null
                    viewModel.returnToModeSelection()
                },
                onDismiss = { showLeaveDialog = false }
            )
        }

        // Hộp thoại hướng dẫn chi tiết (nút "?")
        if (showRulesDialog) {
            GameRulesDialog(onDismiss = { showRulesDialog = false })
        }
    }
}

@Composable
private fun TopHeaderBar(
    modeName: String,
    modeAccent: Color,
    difficultyLevel: Int,
    onBackToModes: () -> Unit,
    onShowRules: () -> Unit,
    onRequestRestart: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onBackToModes,
                modifier = Modifier.testTag("back_to_modes_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MochiCardSurface)
                        .border(1.dp, MochiHairline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_to_modes),
                        tint = MochiPrimaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = MochiPrimaryText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(modeAccent.copy(alpha = 0.16f))
                        .border(1.dp, modeAccent.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 1.5.dp)
                        .testTag("active_mode_badge")
                ) {
                    Text(
                        text = stringResource(
                            R.string.mode_badge_with_level,
                            modeName,
                            difficultyLevel + 1
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = modeAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = onShowRules,
                modifier = Modifier.testTag("rules_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MochiCardSurface)
                        .border(1.dp, MochiHairline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.HelpOutline,
                        contentDescription = stringResource(R.string.cd_game_rules),
                        tint = MochiMutedText,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            val restartCd = stringResource(R.string.cd_restart_game)
            IconButton(
                onClick = onRequestRestart,
                modifier = Modifier
                    .semantics { contentDescription = restartCd }
                    .testTag("restart_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MochiCardSurface)
                        .border(1.dp, MochiHairline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    MochiReplayIcon(
                        tint = MochiMintAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreCardsRow(
    score: Int,
    highScore: Int,
    activeCombo: Int,
    isNewRecord: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val scoreShape = RoundedCornerShape(20.dp)
        Column(
            modifier = Modifier
                .weight(1f)
                .shadow(
                    elevation = 8.dp,
                    shape = scoreShape,
                    ambientColor = Color.Black.copy(alpha = 0.40f)
                )
                .clip(scoreShape)
                .background(MochiCardSurface)
                .border(
                    width = 1.2.dp,
                    color = if (activeCombo > 0) MochiBerryAccent else MochiHairline,
                    shape = scoreShape
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("current_score_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MochiScoreIcon(modifier = Modifier.size(16.dp))
                    Text(
                        text = stringResource(R.string.score_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MochiMutedText,
                        maxLines = 1
                    )
                }
                if (activeCombo > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MochiBerryAccent.copy(alpha = 0.22f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = MochiBerryBright,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = stringResource(R.string.combo_badge, activeCombo),
                            style = MaterialTheme.typography.labelSmall,
                            color = MochiBerryBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.displaySmall,
                color = MochiPrimaryText,
                maxLines = 1,
                modifier = Modifier.testTag("current_score_value")
            )
        }

        val bestShape = RoundedCornerShape(20.dp)
        Column(
            modifier = Modifier
                .weight(1f)
                .shadow(
                    elevation = 8.dp,
                    shape = bestShape,
                    ambientColor = Color.Black.copy(alpha = 0.40f)
                )
                .clip(bestShape)
                .background(MochiCardSurface)
                .border(
                    width = 1.2.dp,
                    color = if (isNewRecord && score > 0) MochiButterAccent.copy(alpha = 0.78f) else MochiHairline,
                    shape = bestShape
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("high_score_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                MochiCrownIcon(modifier = Modifier.size(16.dp))
                Text(
                    text = stringResource(R.string.high_score_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MochiMutedText,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = highScore.toString(),
                style = MaterialTheme.typography.displaySmall,
                color = MochiButterAccent,
                maxLines = 1,
                modifier = Modifier.testTag("high_score_value")
            )
        }
    }
}

/**
 * Vùng hiển thị ngắn gọn điểm cộng/combo sau mỗi lượt đặt (không hiện dòng chữ hướng dẫn dư thừa).
 */
@Composable
private fun ScoreFeedbackPillSlot(
    feedback: ScoreFeedback?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = feedback != null && (feedback.linesCleared > 0 || feedback.totalDelta > 0),
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.9f)
        ) {
            val fb = feedback
            if (fb != null) {
                val isLineClear = fb.linesCleared > 0
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            color = if (isLineClear) {
                                MochiButterAccent.copy(alpha = 0.18f)
                            } else {
                                MochiCardTinted.copy(alpha = 0.92f)
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (isLineClear) {
                                MochiButterAccent.copy(alpha = 0.65f)
                            } else {
                                MochiHairline
                            },
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .testTag("score_feedback_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isLineClear) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MochiButterAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.clear_lines_popup, fb.linesCleared),
                            style = MaterialTheme.typography.labelMedium,
                            color = MochiButterAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (fb.comboCount > 0) {
                        Text(
                            text = stringResource(R.string.combo_bonus_popup, fb.comboCount, fb.comboBonus),
                            style = MaterialTheme.typography.labelMedium,
                            color = MochiBerryBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = stringResource(R.string.points_popup, fb.totalDelta),
                        style = MaterialTheme.typography.labelMedium,
                        color = MochiPrimaryText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Chuyển đổi tọa độ khối đang kéo trên màn hình thành ô neo (anchorRow, anchorCol) trên lưới 8x8.
 * Có hỗ trợ bắt dính nhẹ trong bán kính 0.68 ô để trải nghiệm đặt sát mép lưới mượt mà hơn.
 */
private fun computeSnappedPreview(
    viewModel: GameViewModel,
    trayIndex: Int,
    piece: TrayPiece,
    floatingTopLeft: Offset,
    gridBounds: GridBounds
): PlacementPreview? {
    val cellStep = gridBounds.cellStepPx
    if (cellStep <= 0f) return null

    val exactCol = (floatingTopLeft.x - gridBounds.originInRoot.x) / cellStep
    val exactRow = (floatingTopLeft.y - gridBounds.originInRoot.y) / cellStep

    if (exactRow > GameEngine.BOARD_SIZE + 0.6f ||
        exactRow + piece.shape.rows < -0.6f ||
        exactCol > GameEngine.BOARD_SIZE + 0.6f ||
        exactCol + piece.shape.cols < -0.6f
    ) {
        return null
    }

    val roundedRow = exactRow.roundToInt()
    val roundedCol = exactCol.roundToInt()

    val directPreview = viewModel.previewPlacement(trayIndex, roundedRow, roundedCol)
    if (directPreview != null && directPreview.isValid) {
        return directPreview
    }

    var bestValid: PlacementPreview? = null
    var bestDistance = Float.MAX_VALUE
    for (dr in -1..1) {
        for (dc in -1..1) {
            if (dr == 0 && dc == 0) continue
            val candidateRow = roundedRow + dr
            val candidateCol = roundedCol + dc
            val dist = hypot((candidateRow - exactRow).toDouble(), (candidateCol - exactCol).toDouble()).toFloat()
            if (dist <= 0.68f && dist < bestDistance) {
                val candidate = viewModel.previewPlacement(trayIndex, candidateRow, candidateCol)
                if (candidate != null && candidate.isValid) {
                    bestValid = candidate
                    bestDistance = dist
                }
            }
        }
    }

    if (bestValid != null) return bestValid

    return directPreview?.takeIf { it.occupiedCells.isNotEmpty() }
}
