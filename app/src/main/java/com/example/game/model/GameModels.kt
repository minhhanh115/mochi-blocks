package com.example.game.model

/**
 * Ba chế độ chơi với tốc độ tăng độ khó và điểm cao nhất lưu riêng biệt.
 */
enum class GameMode(
    val storageKey: String,
    val difficultyStepScore: Int
) {
    EASY(storageKey = "easy", difficultyStepScore = 500),
    MEDIUM(storageKey = "medium", difficultyStepScore = 300),
    HARD(storageKey = "hard", difficultyStepScore = 150);

    fun difficultyLevelForScore(score: Int): Int {
        return (score.coerceAtLeast(0)) / difficultyStepScore
    }
}

/**
 * Bốn gam màu pastel ngọt ngào như bánh mochi: hồng phấn, xanh bạc hà, tím lavender và vàng bơ.
 */
enum class BlockColor {
    MOCHI_PINK,
    MOCHI_MINT,
    MOCHI_LAVENDER,
    MOCHI_BUTTER
}

/**
 * Tọa độ (hàng, cột) trên lưới 8x8 hoặc tọa độ tương đối trong một khối.
 */
data class GridCell(
    val row: Int,
    val col: Int
)

/**
 * Định nghĩa hình dạng cố định của một khối (không thể xoay).
 * Mọi tọa độ trong [cells] được chuẩn hóa bắt đầu từ (0, 0).
 */
data class BlockShape(
    val id: String,
    val nameVi: String,
    val cells: List<GridCell>
) {
    val rows: Int = (cells.maxOfOrNull { it.row } ?: 0) + 1
    val cols: Int = (cells.maxOfOrNull { it.col } ?: 0) + 1
    val cellCount: Int = cells.size
}

/**
 * Một khối đang nằm trong khay chờ phía dưới lưới.
 */
data class TrayPiece(
    val instanceId: Long,
    val shape: BlockShape,
    val color: BlockColor
)

/**
 * Lưu thông tin ô đang phát sáng và mờ dần khi bị xóa hàng/cột.
 */
data class ClearingCell(
    val row: Int,
    val col: Int,
    val color: BlockColor
)

/**
 * Thông tin điểm cộng của lượt đặt gần nhất để hiển thị phản hồi trực quan.
 */
data class ScoreFeedback(
    val id: Long,
    val totalDelta: Int,
    val linesCleared: Int,
    val comboCount: Int,
    val comboBonus: Int
)

/**
 * Trạng thái giao diện chúc mừng khi người chơi vừa vượt một mốc điểm của chế độ đang chơi.
 * Mỗi mốc chỉ hiển thị một lần trong suốt một ván chơi.
 */
data class MilestoneCelebration(
    val milestoneScore: Int,
    val level: Int,
    val mode: GameMode
)

/**
 * Dự đoán kết quả khi người chơi đang kéo khối di chuột/ngón tay qua một vị trí trên lưới.
 */
data class PlacementPreview(
    val anchorRow: Int,
    val anchorCol: Int,
    val isValid: Boolean,
    val occupiedCells: Set<GridCell>,
    val previewClearRows: Set<Int>,
    val previewClearCols: Set<Int>
)

/**
 * Trạng thái toàn cục của ứng dụng Mochi Blocks (gồm màn hình chọn chế độ và ván chơi đang diễn ra).
 */
data class GameUiState(
    val selectedMode: GameMode? = null,
    val highScoresByMode: Map<GameMode, Int> = GameMode.entries.associateWith { 0 },
    val board: List<List<BlockColor?>>,
    val tray: List<TrayPiece?>,
    val placeableTrayIndices: Set<Int>,
    val score: Int = 0,
    val highScore: Int = 0,
    val isNewRecord: Boolean = false,
    val difficultyLevel: Int = 0,
    val shownMilestones: Set<Int> = emptySet(),
    val activeMilestoneCelebration: MilestoneCelebration? = null,
    val consecutiveClears: Int = 0,
    val clearingCells: List<ClearingCell> = emptyList(),
    val lastFeedback: ScoreFeedback? = null,
    val isGameOver: Boolean = false
) {
    val activeComboCount: Int
        get() = if (consecutiveClears >= 2) consecutiveClears - 1 else 0
}
