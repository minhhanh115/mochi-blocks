package com.example.game.logic

import com.example.game.model.BlockColor
import com.example.game.model.BlockShape
import com.example.game.model.BlockShapes
import com.example.game.model.ClearingCell
import com.example.game.model.GameMode
import com.example.game.model.GridCell
import com.example.game.model.PlacementPreview
import com.example.game.model.TrayPiece
import kotlin.random.Random

/**
 * Kết quả tính toán thuần túy khi đặt một khối lên lưới 8x8.
 */
data class PlacementOutcome(
    val boardAfterPlacement: List<List<BlockColor?>>,
    val boardAfterClear: List<List<BlockColor?>>,
    val clearedRows: Set<Int>,
    val clearedCols: Set<Int>,
    val clearingCells: List<ClearingCell>,
    val placementPoints: Int,
    val clearPoints: Int,
    val comboBonus: Int,
    val newConsecutiveClears: Int,
    val comboCount: Int
) {
    val linesCleared: Int get() = clearedRows.size + clearedCols.size
    val totalPointsEarned: Int get() = placementPoints + clearPoints + comboBonus
}

/**
 * Bộ máy xử lý luật chơi thuần Kotlin (không phụ thuộc Android UI),
 * dễ kiểm thử và tái sử dụng.
 */
class GameEngine(
    private val random: Random = Random.Default
) {
    companion object {
        const val BOARD_SIZE = 8
        const val TRAY_SIZE = 3
        const val POINTS_PER_CELL = 1
        const val POINTS_PER_LINE = 10
        const val COMBO_MULTIPLIER = 5
    }

    private var nextPieceId = 1L

    fun createEmptyBoard(): List<List<BlockColor?>> {
        return List(BOARD_SIZE) { List<BlockColor?>(BOARD_SIZE) { null } }
    }

    /**
     * Kiểm tra bảng có còn ít nhất một ô trống (tức còn chỗ cho khối 1 ô) hay không.
     */
    fun hasSpaceForSingleCell(board: List<List<BlockColor?>>): Boolean {
        return canPlaceAnywhere(board, BlockShapes.SINGLE_1X1)
    }

    /**
     * Phát 3 khối mới theo chế độ chơi và cấp độ khó hiện tại.
     * Đảm bảo: nếu bảng còn chỗ cho khối 1 ô thì trong 3 khối mới luôn có ít nhất 1 khối đặt được.
     */
    fun generateTray(
        board: List<List<BlockColor?>>,
        mode: GameMode = GameMode.MEDIUM,
        difficultyLevel: Int = 0
    ): List<TrayPiece> {
        val pieces = MutableList(TRAY_SIZE) {
            TrayPiece(
                instanceId = nextPieceId++,
                shape = BlockShapes.randomShape(mode, difficultyLevel, random),
                color = BlockShapes.randomColor(random)
            )
        }

        if (hasSpaceForSingleCell(board) && pieces.none { canPlaceAnywhere(board, it.shape) }) {
            val guaranteedShape = pickGuaranteedPlaceableShape(board, mode, difficultyLevel)
            val replaceIndex = random.nextInt(TRAY_SIZE)
            pieces[replaceIndex] = TrayPiece(
                instanceId = nextPieceId++,
                shape = guaranteedShape,
                color = BlockShapes.randomColor(random)
            )
        }

        return pieces
    }

    private fun pickGuaranteedPlaceableShape(
        board: List<List<BlockColor?>>,
        mode: GameMode,
        difficultyLevel: Int
    ): BlockShape {
        val placeablePool = BlockShapes.allShapes.filter { canPlaceAnywhere(board, it) }
        if (placeablePool.isEmpty()) return BlockShapes.SINGLE_1X1

        // Ưu tiên chọn ngẫu nhiên theo đúng trọng số chế độ trong các khối đặt được
        val placeableSet = placeablePool.toSet()
        repeat(12) {
            val candidate = BlockShapes.randomShape(mode, difficultyLevel, random)
            if (candidate in placeableSet) {
                return candidate
            }
        }
        return placeablePool[random.nextInt(placeablePool.size)]
    }

    /**
     * Kiểm tra khối có thể đặt tại vị trí neo (anchorRow, anchorCol) hay không.
     * Chỉ hợp lệ khi mọi ô đều nằm trong lưới 8x8 và đều đang trống.
     */
    fun canPlace(
        board: List<List<BlockColor?>>,
        shape: BlockShape,
        anchorRow: Int,
        anchorCol: Int
    ): Boolean {
        for (cell in shape.cells) {
            val r = anchorRow + cell.row
            val c = anchorCol + cell.col
            if (r !in 0 until BOARD_SIZE || c !in 0 until BOARD_SIZE) {
                return false
            }
            if (board[r][c] != null) {
                return false
            }
        }
        return true
    }

    /**
     * Kiểm tra một khối có ít nhất một vị trí hợp lệ trên lưới hay không.
     */
    fun canPlaceAnywhere(board: List<List<BlockColor?>>, shape: BlockShape): Boolean {
        val maxRow = BOARD_SIZE - shape.rows
        val maxCol = BOARD_SIZE - shape.cols
        if (maxRow < 0 || maxCol < 0) return false
        for (r in 0..maxRow) {
            for (c in 0..maxCol) {
                if (canPlace(board, shape, r, c)) {
                    return true
                }
            }
        }
        return false
    }

    /**
     * Trả về tập chỉ số các khối trong khay còn có thể đặt được lên lưới.
     */
    fun findPlaceableIndices(board: List<List<BlockColor?>>, tray: List<TrayPiece?>): Set<Int> {
        val result = mutableSetOf<Int>()
        tray.forEachIndexed { index, piece ->
            if (piece != null && canPlaceAnywhere(board, piece.shape)) {
                result.add(index)
            }
        }
        return result
    }

    /**
     * Tính toán xem trước vị trí thả khối và các hàng/cột sẽ được xóa nếu thả tại đó.
     */
    fun computePreview(
        board: List<List<BlockColor?>>,
        piece: TrayPiece,
        anchorRow: Int,
        anchorCol: Int
    ): PlacementPreview {
        val valid = canPlace(board, piece.shape, anchorRow, anchorCol)
        val occupied = piece.shape.cells.map { GridCell(anchorRow + it.row, anchorCol + it.col) }
            .filter { it.row in 0 until BOARD_SIZE && it.col in 0 until BOARD_SIZE }
            .toSet()

        if (!valid) {
            return PlacementPreview(
                anchorRow = anchorRow,
                anchorCol = anchorCol,
                isValid = false,
                occupiedCells = occupied,
                previewClearRows = emptySet(),
                previewClearCols = emptySet()
            )
        }

        val tempBoard = board.mapIndexed { r, rowList ->
            rowList.mapIndexed { c, cellColor ->
                if (GridCell(r, c) in occupied) piece.color else cellColor
            }
        }
        val (fullRows, fullCols) = findFullLines(tempBoard)

        return PlacementPreview(
            anchorRow = anchorRow,
            anchorCol = anchorCol,
            isValid = true,
            occupiedCells = occupied,
            previewClearRows = fullRows,
            previewClearCols = fullCols
        )
    }

    /**
     * Thực hiện đặt khối, tìm các hàng/cột đầy và tính điểm theo đúng luật chơi:
     * - Mỗi ô đặt xuống: 1 điểm.
     * - Mỗi hàng/cột xóa: 10 điểm × tổng số hàng/cột xóa cùng lúc.
     * - Combo: các lượt đặt liên tiếp đều có xóa được cộng thêm 5 × số combo.
     */
    fun placePiece(
        board: List<List<BlockColor?>>,
        piece: TrayPiece,
        anchorRow: Int,
        anchorCol: Int,
        previousConsecutiveClears: Int
    ): PlacementOutcome? {
        if (!canPlace(board, piece.shape, anchorRow, anchorCol)) {
            return null
        }

        val placedSet = piece.shape.cells
            .map { GridCell(anchorRow + it.row, anchorCol + it.col) }
            .toSet()

        val boardAfterPlacement = board.mapIndexed { r, rowList ->
            rowList.mapIndexed { c, existing ->
                if (GridCell(r, c) in placedSet) piece.color else existing
            }
        }

        val (fullRows, fullCols) = findFullLines(boardAfterPlacement)
        val linesCleared = fullRows.size + fullCols.size

        val clearingCells = mutableListOf<ClearingCell>()
        val boardAfterClear = boardAfterPlacement.mapIndexed { r, rowList ->
            rowList.mapIndexed { c, color ->
                if (r in fullRows || c in fullCols) {
                    if (color != null) {
                        clearingCells.add(ClearingCell(r, c, color))
                    }
                    null
                } else {
                    color
                }
            }
        }

        val placementPoints = piece.shape.cellCount * POINTS_PER_CELL
        val clearPoints = if (linesCleared > 0) {
            linesCleared * POINTS_PER_LINE * linesCleared
        } else {
            0
        }

        val newConsecutiveClears = if (linesCleared > 0) previousConsecutiveClears + 1 else 0
        val comboCount = if (newConsecutiveClears >= 2) newConsecutiveClears - 1 else 0
        val comboBonus = if (comboCount > 0) COMBO_MULTIPLIER * comboCount else 0

        return PlacementOutcome(
            boardAfterPlacement = boardAfterPlacement,
            boardAfterClear = boardAfterClear,
            clearedRows = fullRows,
            clearedCols = fullCols,
            clearingCells = clearingCells,
            placementPoints = placementPoints,
            clearPoints = clearPoints,
            comboBonus = comboBonus,
            newConsecutiveClears = newConsecutiveClears,
            comboCount = comboCount
        )
    }

    /**
     * Trả về danh sách chỉ số hàng đầy và cột đầy trên lưới 8x8.
     */
    fun findFullLines(board: List<List<BlockColor?>>): Pair<Set<Int>, Set<Int>> {
        val fullRows = mutableSetOf<Int>()
        val fullCols = mutableSetOf<Int>()

        for (r in 0 until BOARD_SIZE) {
            if ((0 until BOARD_SIZE).all { c -> board[r][c] != null }) {
                fullRows.add(r)
            }
        }
        for (c in 0 until BOARD_SIZE) {
            if ((0 until BOARD_SIZE).all { r -> board[r][c] != null }) {
                fullCols.add(c)
            }
        }
        return fullRows to fullCols
    }
}
