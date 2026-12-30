package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.R
import com.example.game.model.BlockColor
import com.example.game.model.GameMode
import com.example.ui.components.GameRulesDialog
import com.example.ui.components.MochiCrownIcon
import com.example.ui.components.MochiMascotEmblem
import com.example.ui.components.MochiPastelBackground
import com.example.ui.components.drawMochiBlockTile
import com.example.ui.theme.MochiBerryAccent
import com.example.ui.theme.MochiBerryBright
import com.example.ui.theme.MochiBoardFrame
import com.example.ui.theme.MochiButterAccent
import com.example.ui.theme.MochiCardSurface
import com.example.ui.theme.MochiCardTinted
import com.example.ui.theme.MochiHairline
import com.example.ui.theme.MochiMintAccent
import com.example.ui.theme.MochiMutedText
import com.example.ui.theme.MochiPinkGlow
import com.example.ui.theme.MochiPrimaryText

/**
 * Màn hình chọn chế độ khi mở game Mochi Blocks: Dễ, Trung bình và Khó,
 * hiển thị kỷ lục lưu riêng cho từng chế độ.
 */
@Composable
fun ModeSelectionScreen(
    highScoresByMode: Map<GameMode, Int>,
    onSelectMode: (GameMode) -> Unit,
    modifier: Modifier = Modifier
) {
    var showRulesDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("mode_selection_screen")
    ) {
        MochiPastelBackground()

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val maxContentWidth = min(maxWidth, 460.dp)

            Column(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Thanh công cụ góc trên: nút hướng dẫn luật chơi
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = { showRulesDialog = true },
                        modifier = Modifier.testTag("menu_rules_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MochiCardSurface)
                                .border(1.dp, MochiHairline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.HelpOutline,
                                contentDescription = stringResource(R.string.cd_game_rules),
                                tint = MochiMutedText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Biểu tượng khối mochi mặt cười & tên game
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .shadow(14.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.50f))
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(MochiCardTinted, MochiCardSurface)
                            )
                        )
                        .border(2.dp, MochiPinkGlow.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    MochiMascotEmblem(modifier = Modifier.size(64.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = MochiPrimaryText,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.mode_select_label),
                    style = MaterialTheme.typography.titleMedium,
                    color = MochiMutedText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))

                // 3 thẻ chế độ chơi: Dễ, Trung bình, Khó (nhãn ngắn gọn)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ModeCard(
                        title = stringResource(R.string.mode_easy_name),
                        milestoneTag = stringResource(R.string.mode_easy_tag),
                        highScore = highScoresByMode[GameMode.EASY] ?: 0,
                        accentColor = MochiMintAccent,
                        blockColor = BlockColor.MOCHI_MINT,
                        blockCount = 1,
                        onClick = { onSelectMode(GameMode.EASY) },
                        modifier = Modifier.testTag("mode_card_easy")
                    )

                    ModeCard(
                        title = stringResource(R.string.mode_medium_name),
                        milestoneTag = stringResource(R.string.mode_medium_tag),
                        highScore = highScoresByMode[GameMode.MEDIUM] ?: 0,
                        accentColor = MochiButterAccent,
                        blockColor = BlockColor.MOCHI_BUTTER,
                        blockCount = 2,
                        onClick = { onSelectMode(GameMode.MEDIUM) },
                        modifier = Modifier.testTag("mode_card_medium")
                    )

                    ModeCard(
                        title = stringResource(R.string.mode_hard_name),
                        milestoneTag = stringResource(R.string.mode_hard_tag),
                        highScore = highScoresByMode[GameMode.HARD] ?: 0,
                        accentColor = MochiBerryBright,
                        blockColor = BlockColor.MOCHI_PINK,
                        blockCount = 3,
                        onClick = { onSelectMode(GameMode.HARD) },
                        modifier = Modifier.testTag("mode_card_hard")
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        if (showRulesDialog) {
            GameRulesDialog(onDismiss = { showRulesDialog = false })
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    milestoneTag: String,
    highScore: Int,
    accentColor: Color,
    blockColor: BlockColor,
    blockCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(24.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = Color.Black.copy(alpha = 0.42f),
                spotColor = accentColor.copy(alpha = 0.25f)
            )
            .clip(cardShape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        MochiCardSurface,
                        MochiCardTinted.copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                width = 1.4.dp,
                color = accentColor.copy(alpha = 0.55f),
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MochiBoardFrame)
                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            ModePreviewGlyph(
                blockColor = blockColor,
                blockCount = blockCount,
                modifier = Modifier.size(36.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MochiPrimaryText,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accentColor.copy(alpha = 0.14f))
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = milestoneTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MochiBoardFrame)
                        .border(1.dp, MochiHairline, RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MochiCrownIcon(modifier = Modifier.size(13.dp))
                    Text(
                        text = stringResource(R.string.mode_best_label, highScore),
                        style = MaterialTheme.typography.labelSmall,
                        color = MochiButterAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.mode_play_cta),
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun ModePreviewGlyph(
    blockColor: BlockColor,
    blockCount: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (blockCount) {
            1 -> {
                // Dễ: 1 khối mochi vuông mềm nhỏ gọn
                val tile = size.minDimension * 0.62f
                val offset = (size.minDimension - tile) * 0.5f
                drawMochiBlockTile(
                    topLeft = Offset(offset, offset),
                    tileSize = tile,
                    color = blockColor
                )
            }
            2 -> {
                // Trung bình: khối chữ L nhỏ 3 ô cân bằng
                val cell = size.minDimension * 0.44f
                val gap = size.minDimension * 0.06f
                val start = (size.minDimension - (cell * 2f + gap)) * 0.5f
                drawMochiBlockTile(Offset(start, start), cell, blockColor)
                drawMochiBlockTile(Offset(start, start + cell + gap), cell, blockColor)
                drawMochiBlockTile(Offset(start + cell + gap, start + cell + gap), cell, blockColor)
            }
            else -> {
                // Khó: khối chữ T 4 ô nổi bật
                val cell = size.minDimension * 0.30f
                val gap = size.minDimension * 0.04f
                val totalW = cell * 3f + gap * 2f
                val totalH = cell * 2f + gap
                val startX = (size.width - totalW) * 0.5f
                val startY = (size.height - totalH) * 0.5f
                drawMochiBlockTile(Offset(startX, startY), cell, blockColor)
                drawMochiBlockTile(Offset(startX + cell + gap, startY), cell, blockColor)
                drawMochiBlockTile(Offset(startX + (cell + gap) * 2f, startY), cell, blockColor)
                drawMochiBlockTile(Offset(startX + cell + gap, startY + cell + gap), cell, blockColor)
            }
        }
    }
}

@Composable
fun modeDisplayName(mode: GameMode): String = when (mode) {
    GameMode.EASY -> stringResource(R.string.mode_easy_name)
    GameMode.MEDIUM -> stringResource(R.string.mode_medium_name)
    GameMode.HARD -> stringResource(R.string.mode_hard_name)
}

fun modeAccentColor(mode: GameMode): Color = when (mode) {
    GameMode.EASY -> MochiMintAccent
    GameMode.MEDIUM -> MochiButterAccent
    GameMode.HARD -> MochiBerryAccent
}
