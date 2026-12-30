package com.example.game.model

import kotlin.random.Random

/**
 * Trọng số xác suất cho 4 bậc kích thước/độ phức tạp khối theo chế độ chơi và cấp độ khó hiện tại.
 */
data class ShapeDifficultyWeights(
    val tinyWeight: Int,
    val smallWeight: Int,
    val complexWeight: Int,
    val largeWeight: Int
) {
    val total: Int get() = tinyWeight + smallWeight + complexWeight + largeWeight
}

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

    // Phân nhóm theo kích thước và độ phức tạp để điều chỉnh độ khó tăng dần theo chế độ
    val tinyGroup = listOf(SINGLE_1X1, LINE_2_H, LINE_2_V)
    val smallGroup = listOf(
        LINE_3_H, LINE_3_V,
        SQUARE_2X2,
        L3_BOTTOM_LEFT, L3_BOTTOM_RIGHT, L3_TOP_LEFT, L3_TOP_RIGHT
    )
    val complexGroup = listOf(
        LINE_4_H, LINE_4_V,
        L4_NORMAL, L4_MIRROR, L4_FLAT_R, L4_FLAT_L,
        T_DOWN, T_UP, T_RIGHT, T_LEFT,
        Z_H, Z_V, S_H, S_V
    )
    val largeGroup = listOf(LINE_5_H, LINE_5_V, SQUARE_3X3)

    val allShapes: List<BlockShape> = tinyGroup + smallGroup + complexGroup + largeGroup

    /**
     * Tính trọng số nhóm khối theo chế độ chơi và cấp độ khó (bắt đầu từ 0):
     * - Dễ: ban đầu chủ yếu khối nhỏ, tăng chậm mỗi 500 điểm.
     * - Trung bình: cân bằng, tăng mỗi 300 điểm.
     * - Khó: ngay từ đầu đã có nhiều khối lớn & phức tạp, tăng nhanh mỗi 150 điểm.
     */
    fun weightsFor(mode: GameMode, difficultyLevel: Int): ShapeDifficultyWeights {
        val level = difficultyLevel.coerceAtLeast(0)
        return when (mode) {
            GameMode.EASY -> {
                val step = level.coerceAtMost(8)
                ShapeDifficultyWeights(
                    tinyWeight = (44 - step * 3).coerceAtLeast(18),
                    smallWeight = (42 - step * 2).coerceAtLeast(24),
                    complexWeight = (12 + step * 3).coerceAtMost(36),
                    largeWeight = (2 + step * 2).coerceAtMost(22)
                )
            }
            GameMode.MEDIUM -> {
                val step = level.coerceAtMost(7)
                ShapeDifficultyWeights(
                    tinyWeight = (26 - step * 2).coerceAtLeast(10),
                    smallWeight = (36 - step * 2).coerceAtLeast(20),
                    complexWeight = (28 + step * 2).coerceAtMost(42),
                    largeWeight = (10 + step * 2).coerceAtMost(28)
                )
            }
            GameMode.HARD -> {
                val step = level.coerceAtMost(6)
                ShapeDifficultyWeights(
                    tinyWeight = (12 - step).coerceAtLeast(5),
                    smallWeight = (24 - step * 2).coerceAtLeast(12),
                    complexWeight = (38 + step).coerceAtMost(45),
                    largeWeight = (26 + step * 2).coerceAtMost(38)
                )
            }
        }
    }

    /**
     * Chọn ngẫu nhiên một khối theo chế độ chơi và cấp độ khó hiện tại.
     */
    fun randomShape(
        mode: GameMode = GameMode.MEDIUM,
        difficultyLevel: Int = 0,
        random: Random = Random.Default
    ): BlockShape {
        val w = weightsFor(mode, difficultyLevel)
        val roll = random.nextInt(w.total)
        val group = when {
            roll < w.tinyWeight -> tinyGroup
            roll < w.tinyWeight + w.smallWeight -> smallGroup
            roll < w.tinyWeight + w.smallWeight + w.complexWeight -> complexGroup
            else -> largeGroup
        }
        return group[random.nextInt(group.size)]
    }

    fun randomColor(random: Random = Random.Default): BlockColor {
        val values = BlockColor.entries
        return values[random.nextInt(values.size)]
    }
}
