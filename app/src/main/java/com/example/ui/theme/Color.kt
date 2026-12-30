package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.game.model.BlockColor

// Bảng màu nền tối dịu mắt (Midnight Plum-Cocoa) giúp các khối mochi pastel nổi bật rõ nét
val MochiDarkTop = Color(0xFF151120)
val MochiDarkMid = Color(0xFF1D172B)
val MochiDarkBottom = Color(0xFF120F1C)
val MochiCardSurface = Color(0xFF241E35)
val MochiCardTinted = Color(0xFF2D2642)
val MochiBoardFrame = Color(0xFF191427)
val MochiCellEmpty = Color(0xFF251F38)
val MochiCellBorder = Color(0xFF3A3154)
val MochiHairline = Color(0xFF3E3559)

// Chữ màu kem sáng tương phản cao, đọc cực kỳ rõ trên nền tối
val MochiPrimaryText = Color(0xFFFAF6F2)
val MochiMutedText = Color(0xFFBDB3CE)
val MochiOnAccentText = Color(0xFF1B1424)
val MochiFaceInk = Color(0xFF3E2D30)

// Màu nhấn sáng rõ trên nền tối cho chữ, huy hiệu và nút bấm
val MochiBerryAccent = Color(0xFFF48FB6)
val MochiBerryBright = Color(0xFFFFB8D4)
val MochiMintAccent = Color(0xFF7CE6C6)
val MochiLavenderAccent = Color(0xFFCBB2FA)
val MochiButterAccent = Color(0xFFFFDF85)
val MochiWarningCoral = Color(0xFFFF7B8D)

// 4 gam màu pastel bánh mochi (hồng phấn, xanh bạc hà, tím lavender, vàng bơ)
val MochiPinkLight = Color(0xFFFFE5F0)
val MochiPinkMain = Color(0xFFF8A5C2)
val MochiPinkDeep = Color(0xFFD66E94)
val MochiPinkGlow = Color(0xFFFDC4D8)

val MochiMintLight = Color(0xFFE0FBF1)
val MochiMintMain = Color(0xFF8BE2C6)
val MochiMintDeep = Color(0xFF4EB394)
val MochiMintGlow = Color(0xFFB9F2DF)

val MochiLavenderLight = Color(0xFFF1E9FF)
val MochiLavenderMain = Color(0xFFC6ABF8)
val MochiLavenderDeep = Color(0xFF8E6CD4)
val MochiLavenderGlow = Color(0xFFDFCEFF)

val MochiButterLight = Color(0xFFFFF8D6)
val MochiButterMain = Color(0xFFFDD982)
val MochiButterDeep = Color(0xFFD9A33D)
val MochiButterGlow = Color(0xFFFFEBB3)

/**
 * Bộ 4 sắc độ giúp mỗi khối mochi trông mềm mịn, bo tròn căng phồng như bánh mochi thật.
 */
data class BlockTilePalette(
    val highlight: Color,
    val main: Color,
    val deep: Color,
    val glow: Color
)

fun BlockColor.toPalette(): BlockTilePalette = when (this) {
    BlockColor.MOCHI_PINK -> BlockTilePalette(
        highlight = MochiPinkLight,
        main = MochiPinkMain,
        deep = MochiPinkDeep,
        glow = MochiPinkGlow
    )
    BlockColor.MOCHI_MINT -> BlockTilePalette(
        highlight = MochiMintLight,
        main = MochiMintMain,
        deep = MochiMintDeep,
        glow = MochiMintGlow
    )
    BlockColor.MOCHI_LAVENDER -> BlockTilePalette(
        highlight = MochiLavenderLight,
        main = MochiLavenderMain,
        deep = MochiLavenderDeep,
        glow = MochiLavenderGlow
    )
    BlockColor.MOCHI_BUTTER -> BlockTilePalette(
        highlight = MochiButterLight,
        main = MochiButterMain,
        deep = MochiButterDeep,
        glow = MochiButterGlow
    )
}
