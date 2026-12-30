package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.MochiBerryAccent
import com.example.ui.theme.MochiBerryBright
import com.example.ui.theme.MochiBoardFrame
import com.example.ui.theme.MochiButterAccent
import com.example.ui.theme.MochiCardSurface
import com.example.ui.theme.MochiCardTinted
import com.example.ui.theme.MochiHairline
import com.example.ui.theme.MochiLavenderGlow
import com.example.ui.theme.MochiMintAccent
import com.example.ui.theme.MochiMintGlow
import com.example.ui.theme.MochiMutedText
import com.example.ui.theme.MochiOnAccentText
import com.example.ui.theme.MochiPinkGlow
import com.example.ui.theme.MochiPrimaryText

/**
 * Giao diện chúc mừng phong cách mochi khi điểm vượt mốc của chế độ đang chơi:
 * khối mochi mặt cười nhún nhảy, pháo giấy pastel toàn màn hình và mốc điểm vừa đạt.
 */
@Composable
fun MochiMilestoneCelebrationDialog(
    milestoneScore: Int,
    level: Int,
    modeName: String,
    modeAccent: Color,
    onContinue: () -> Unit
) {
    val bounceTransition = rememberInfiniteTransition(label = "mochi_celebrate_bounce")
    val mascotScale by bounceTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_scale"
    )

    Dialog(
        onDismissRequest = onContinue,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.48f))
                .testTag("milestone_celebration_dialog"),
            contentAlignment = Alignment.Center
        ) {
            // Lớp pháo giấy pastel bay lấp lánh toàn màn hình
            MochiConfettiCanvas(modifier = Modifier.fillMaxSize())

            val cardShape = RoundedCornerShape(32.dp)
            Surface(
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MochiPinkGlow,
                                MochiButterAccent,
                                MochiMintGlow
                            )
                        ),
                        shape = cardShape
                    ),
                shape = cardShape,
                color = MochiCardSurface,
                shadowElevation = 22.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Khối mochi mặt cười nổi bật trong vầng sáng pastel
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        MochiPinkGlow.copy(alpha = 0.28f),
                                        MochiCardTinted
                                    )
                                )
                            )
                            .border(1.5.dp, MochiPinkGlow.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        MochiMascotEmblem(
                            modifier = Modifier
                                .size(68.dp)
                                .scale(mascotScale)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Nhãn chế độ & cấp mới
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(modeAccent.copy(alpha = 0.18f))
                            .border(1.dp, modeAccent.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.mode_badge_with_level,
                                modeName,
                                level + 1
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = modeAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.milestone_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MochiPrimaryText,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Huy hiệu mốc điểm vừa đạt
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(MochiBoardFrame)
                            .border(1.2.dp, MochiButterAccent.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MochiCrownIcon(modifier = Modifier.size(22.dp))
                        Text(
                            text = stringResource(R.string.milestone_score_value, milestoneScore),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MochiButterAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("milestone_score_text")
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = onContinue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("milestone_continue_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MochiBerryAccent,
                            contentColor = MochiOnAccentText
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.milestone_continue_button),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Hộp thoại kết thúc ván chơi nền tối pastel dễ đọc, dùng bộ icon mochi đồng bộ cho
 * biểu tượng thua, điểm hiện tại, điểm cao nhất, nút "Chơi lại" và nút "Chọn chế độ".
 */
@Composable
fun GameOverDialog(
    modeName: String,
    modeAccent: Color,
    score: Int,
    highScore: Int,
    isNewRecord: Boolean,
    onPlayAgain: () -> Unit,
    onBackToModes: () -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        val dialogShape = RoundedCornerShape(30.dp)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.6.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MochiPinkGlow.copy(alpha = 0.72f),
                            MochiMintGlow.copy(alpha = 0.65f),
                            MochiLavenderGlow.copy(alpha = 0.72f)
                        )
                    ),
                    shape = dialogShape
                )
                .testTag("game_over_dialog"),
            shape = dialogShape,
            color = MochiCardSurface,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MochiGameOverEmblem(modifier = Modifier.size(64.dp))

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(modeAccent.copy(alpha = 0.16f))
                        .border(1.dp, modeAccent.copy(alpha = 0.55f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = modeName,
                        style = MaterialTheme.typography.labelMedium,
                        color = modeAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.game_over_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MochiPrimaryText,
                    textAlign = TextAlign.Center
                )

                if (isNewRecord && score > 0) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MochiButterAccent.copy(alpha = 0.18f))
                            .border(1.2.dp, MochiButterAccent.copy(alpha = 0.65f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MochiCrownIcon(modifier = Modifier.size(18.dp))
                        Text(
                            text = stringResource(R.string.new_record_badge),
                            style = MaterialTheme.typography.labelLarge,
                            color = MochiButterAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DialogScoreBox(
                        label = stringResource(R.string.game_over_score_label),
                        value = score.toString(),
                        accent = MochiBerryBright,
                        icon = { MochiScoreIcon(modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                    DialogScoreBox(
                        label = stringResource(R.string.game_over_best_label),
                        value = highScore.toString(),
                        accent = MochiButterAccent,
                        icon = { MochiCrownIcon(modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("play_again_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MochiBerryAccent,
                        contentColor = MochiOnAccentText
                    )
                ) {
                    MochiReplayIcon(
                        tint = MochiOnAccentText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.play_again_button),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onBackToModes,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("game_over_back_to_modes_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MochiHairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MochiPrimaryText
                    )
                ) {
                    Text(
                        text = stringResource(R.string.back_to_modes_button),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogScoreBox(
    label: String,
    value: String,
    accent: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MochiBoardFrame)
            .border(1.dp, MochiHairline, RoundedCornerShape(18.dp))
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            icon()
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MochiMutedText,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = accent,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Hộp thoại xác nhận bắt đầu ván mới.
 */
@Composable
fun RestartConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MochiCardSurface,
        titleContentColor = MochiPrimaryText,
        textContentColor = MochiMutedText,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = stringResource(R.string.restart_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MochiPrimaryText
            )
        },
        text = {
            Text(
                text = stringResource(R.string.restart_dialog_message),
                style = MaterialTheme.typography.bodyLarge,
                color = MochiMutedText
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_restart_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MochiBerryAccent,
                    contentColor = MochiOnAccentText
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.restart_confirm),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_restart_button")
            ) {
                Text(
                    text = stringResource(R.string.cancel_button),
                    color = MochiMintAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

/**
 * Hộp thoại xác nhận quay lại màn hình chọn chế độ khi đang có điểm trong ván.
 */
@Composable
fun LeaveGameConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MochiCardSurface,
        titleContentColor = MochiPrimaryText,
        textContentColor = MochiMutedText,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = stringResource(R.string.leave_dialog_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MochiPrimaryText
            )
        },
        text = {
            Text(
                text = stringResource(R.string.leave_dialog_message),
                style = MaterialTheme.typography.bodyLarge,
                color = MochiMutedText
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_leave_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MochiBerryAccent,
                    contentColor = MochiOnAccentText
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.leave_confirm),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_leave_button")
            ) {
                Text(
                    text = stringResource(R.string.cancel_button),
                    color = MochiMintAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

/**
 * Hộp thoại hướng dẫn chi tiết luật chơi, tính điểm và 3 chế độ (mở qua nút "?").
 */
@Composable
fun GameRulesDialog(
    onDismiss: () -> Unit
) {
    val rules = listOf(
        stringResource(R.string.rules_item_1),
        stringResource(R.string.rules_item_2),
        stringResource(R.string.rules_item_3),
        stringResource(R.string.rules_item_4),
        stringResource(R.string.rules_item_5)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MochiCardSurface,
        titleContentColor = MochiPrimaryText,
        textContentColor = MochiMutedText,
        shape = RoundedCornerShape(26.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MochiMascotEmblem(modifier = Modifier.size(32.dp))
                Text(
                    text = stringResource(R.string.rules_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MochiPrimaryText,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rules.forEachIndexed { idx, rule ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(22.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MochiCardTinted),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MochiMintAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = rule,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MochiPrimaryText.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("rules_close_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MochiMintAccent,
                    contentColor = MochiOnAccentText
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.rules_close),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}
