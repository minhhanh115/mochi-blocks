package com.example.game.model

import kotlin.random.Random

/**
 * Kho hình dạng chuẩn của trò chơi Mochi Blocks.
 * Bao gồm: 1 ô, thanh 2-5 ô (ngang/dọc), vuông 2x2 và 3x3, chữ L, chữ T và chữ Z.
 * Khối không xoay được trong quá trình chơi.
 */
object BlockShapes {

    private fun shape(id: String, nameVi: String, vararg coords: Pair<Int, Int>): BlockShape {
        return BlockShape(
            id = id,
            nameVi = nameVi,
            cells = coords.map { (r, c) -> GridCell(r, c) }
        )
    }

    // 1 ô
    val SINGLE_1X1 = shape("dot_1", "khối đơn 1 ô", 0 to 0)

    // Thanh 2-5 ô (ngang và dọc)
    val LINE_2_H = shape("line_2_h", "thanh ngang 2 ô", 0 to 0, 0 to 1)
    val LINE_2_V = shape("line_2_v", "thanh dọc 2 ô", 0 to 0, 1 to 0)
    val LINE_3_H = shape("line_3_h", "thanh ngang 3 ô", 0 to 0, 0 to 1, 0 to 2)
    val LINE_3_V = shape("line_3_v", "thanh dọc 3 ô", 0 to 0, 1 to 0, 2 to 0)
    val LINE_4_H = shape("line_4_h", "thanh ngang 4 ô", 0 to 0, 0 to 1, 0 to 2, 0 to 3)
    val LINE_4_V = shape("line_4_v", "thanh dọc 4 ô", 0 to 0, 1 to 0, 2 to 0, 3 to 0)
    val LINE_5_H = shape("line_5_h", "thanh ngang 5 ô", 0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4)
    val LINE_5_V = shape("line_5_v", "thanh dọc 5 ô", 0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0)

    // Vuông 2x2 và 3x3
    val SQUARE_2X2 = shape(
        "square_2x2",
        "khối vuông 2x2",
        0 to 0, 0 to 1,
        1 to 0, 1 to 1
    )
    val SQUARE_3X3 = shape(
        "square_3x3",
        "khối vuông 3x3",
        0 to 0, 0 to 1, 0 to 2,
        1 to 0, 1 to 1, 1 to 2,
        2 to 0, 2 to 1, 2 to 2
    )

    // Chữ L (góc 3 ô và chữ L 4 ô ở các hướng cố định)
    val L3_BOTTOM_LEFT = shape("l3_bl", "chữ L nhỏ", 0 to 0, 1 to 0, 1 to 1)
    val L3_BOTTOM_RIGHT = shape("l3_br", "chữ L nhỏ", 0 to 1, 1 to 0, 1 to 1)
    val L3_TOP_LEFT = shape("l3_tl", "chữ L nhỏ", 0 to 0, 0 to 1, 1 to 0)
    val L3_TOP_RIGHT = shape("l3_tr", "chữ L nhỏ", 0 to 0, 0 to 1, 1 to 1)

    val L4_NORMAL = shape("l4_n", "chữ L", 0 to 0, 1 to 0, 2 to 0, 2 to 1)
    val L4_MIRROR = shape("l4_m", "chữ L", 0 to 1, 1 to 1, 2 to 1, 2 to 0)
    val L4_FLAT_R = shape("l4_fr", "chữ L", 0 to 0, 1 to 0, 1 to 1, 1 to 2)
    val L4_FLAT_L = shape("l4_fl", "chữ L", 0 to 2, 1 to 0, 1 to 1, 1 to 2)

    // Chữ T (4 hướng cố định)
    val T_DOWN = shape("t_down", "chữ T", 0 to 0, 0 to 1, 0 to 2, 1 to 1)
    val T_UP = shape("t_up", "chữ T", 0 to 1, 1 to 0, 1 to 1, 1 to 2)
    val T_RIGHT = shape("t_right", "chữ T", 0 to 0, 1 to 0, 2 to 0, 1 to 1)
    val T_LEFT = shape("t_left", "chữ T", 0 to 1, 1 to 1, 2 to 1, 1 to 0)

    // Chữ Z (4 hướng cố định gồm Z và Z đảo)
    val Z_H = shape("z_h", "chữ Z", 0 to 0, 0 to 1, 1 to 1, 1 to 2)
    val Z_V = shape("z_v", "chữ Z", 0 to 1, 1 to 0, 1 to 1, 2 to 0)
    val S_H = shape("s_h", "chữ Z", 0 to 1, 0 to 2, 1 to 0, 1 to 1)
    val S_V = shape("s_v", "chữ Z", 0 to 0, 1 to 0, 1 to 1, 2 to 1)

    val singleGroup = listOf(SINGLE_1X1)
    val barGroup = listOf(
        LINE_2_H, LINE_2_V,
        LINE_3_H, LINE_3_V,
        LINE_4_H, LINE_4_V,
        LINE_5_H, LINE_5_V
    )
    val squareGroup = listOf(SQUARE_2X2, SQUARE_2X2, SQUARE_3X3)
    val lGroup = listOf(
        L3_BOTTOM_LEFT, L3_BOTTOM_RIGHT, L3_TOP_LEFT, L3_TOP_RIGHT,
        L4_NORMAL, L4_MIRROR, L4_FLAT_R, L4_FLAT_L
    )
    val tGroup = listOf(T_DOWN, T_UP, T_RIGHT, T_LEFT)
    val zGroup = listOf(Z_H, Z_V, S_H, S_V)

    val allShapes: List<BlockShape> = (
        singleGroup + barGroup + listOf(SQUARE_2X2, SQUARE_3X3) + lGroup + tGroup + zGroup
    )

    /**
     * Chọn ngẫu nhiên một khối theo phân bố cân bằng giữa các nhóm hình.
     */
    fun randomShape(random: Random = Random.Default): BlockShape {
        val roll = random.nextInt(100)
        val group = when {
            roll < 10 -> singleGroup
            roll < 38 -> barGroup
            roll < 54 -> squareGroup
            roll < 72 -> lGroup
            roll < 86 -> tGroup
            else -> zGroup
        }
        return group[random.nextInt(group.size)]
    }

    fun randomColor(random: Random = Random.Default): BlockColor {
        val values = BlockColor.entries
        return values[random.nextInt(values.size)]
    }
}
