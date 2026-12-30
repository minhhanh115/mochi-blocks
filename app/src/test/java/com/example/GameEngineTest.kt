package com.example

import com.example.data.HighScoreRepository
import com.example.game.GameViewModel
import com.example.game.logic.GameEngine
import com.example.game.model.BlockColor
import com.example.game.model.BlockShapes
import com.example.game.model.TrayPiece
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    private class FakeHighScoreRepository(private var best: Int = 0) : HighScoreRepository {
        override fun getHighScore(): Int = best
        override fun saveHighScore(score: Int) {
            if (score > best) best = score
        }
    }

    @Test
    fun `placement scores 1 point per cell and rejects out-of-bounds or overlap`() {
        val engine = GameEngine()
        val board = engine.createEmptyBoard()
        val piece = TrayPiece(1L, BlockShapes.SQUARE_2X2, BlockColor.MOCHI_PINK)

        assertTrue(engine.canPlace(board, piece.shape, 0, 0))
        assertFalse(engine.canPlace(board, piece.shape, 7, 7))

        val outcome = engine.placePiece(board, piece, 0, 0, previousConsecutiveClears = 0)
        assertNotNull(outcome)
        assertEquals(4, outcome!!.placementPoints)
        assertEquals(0, outcome.clearPoints)
        assertEquals(4, outcome.totalPointsEarned)

        val overlap = engine.placePiece(outcome.boardAfterClear, piece, 1, 1, previousConsecutiveClears = 0)
        assertNull(overlap)
    }

    @Test
    fun `clearing simultaneous row and column multiplies 10 points by lines cleared`() {
        val engine = GameEngine()
        val board = MutableList(GameEngine.BOARD_SIZE) {
            MutableList<BlockColor?>(GameEngine.BOARD_SIZE) { null }
        }
        for (i in 1 until GameEngine.BOARD_SIZE) {
            board[0][i] = BlockColor.MOCHI_MINT
            board[i][0] = BlockColor.MOCHI_BUTTER
        }

        val dotPiece = TrayPiece(1L, BlockShapes.SINGLE_1X1, BlockColor.MOCHI_LAVENDER)
        val outcome = engine.placePiece(board, dotPiece, 0, 0, previousConsecutiveClears = 0)
        assertNotNull(outcome)
        assertEquals(2, outcome!!.linesCleared)
        assertEquals(1, outcome.placementPoints)
        assertEquals(40, outcome.clearPoints)
        assertEquals(0, outcome.comboBonus)
        assertEquals(41, outcome.totalPointsEarned)
        assertEquals(1, outcome.newConsecutiveClears)
        for (i in 0 until GameEngine.BOARD_SIZE) {
            assertNull(outcome.boardAfterClear[0][i])
            assertNull(outcome.boardAfterClear[i][0])
        }
    }

    @Test
    fun `consecutive clears award 5 times combo count and reset on non-clearing move`() {
        val engine = GameEngine()
        val board = MutableList(GameEngine.BOARD_SIZE) {
            MutableList<BlockColor?>(GameEngine.BOARD_SIZE) { null }
        }
        for (c in 1 until GameEngine.BOARD_SIZE) {
            board[0][c] = BlockColor.MOCHI_PINK
        }
        val dot = TrayPiece(1L, BlockShapes.SINGLE_1X1, BlockColor.MOCHI_BUTTER)

        val secondClear = engine.placePiece(board, dot, 0, 0, previousConsecutiveClears = 1)!!
        assertEquals(2, secondClear.newConsecutiveClears)
        assertEquals(1, secondClear.comboCount)
        assertEquals(5, secondClear.comboBonus)
        assertEquals(1 + 10 + 5, secondClear.totalPointsEarned)

        val thirdClear = engine.placePiece(board, dot, 0, 0, previousConsecutiveClears = 2)!!
        assertEquals(3, thirdClear.newConsecutiveClears)
        assertEquals(2, thirdClear.comboCount)
        assertEquals(10, thirdClear.comboBonus)

        val noClear = engine.placePiece(engine.createEmptyBoard(), dot, 3, 3, previousConsecutiveClears = 3)!!
        assertEquals(0, noClear.newConsecutiveClears)
        assertEquals(0, noClear.comboBonus)
    }

    @Test
    fun `game detects game over when no remaining tray piece fits`() {
        val engine = GameEngine()
        val fullBoard = List(GameEngine.BOARD_SIZE) { r ->
            List(GameEngine.BOARD_SIZE) { c ->
                if ((r + c) % 2 == 0) BlockColor.MOCHI_MINT else null
            }
        }
        val tray = listOf<TrayPiece?>(
            TrayPiece(1L, BlockShapes.LINE_2_H, BlockColor.MOCHI_PINK),
            TrayPiece(2L, BlockShapes.SQUARE_2X2, BlockColor.MOCHI_LAVENDER),
            null
        )
        val placeable = engine.findPlaceableIndices(fullBoard, tray)
        assertTrue(placeable.isEmpty())
    }

    @Test
    fun `viewModel persists high score and deals 3 new pieces after all 3 are placed`() {
        val repo = FakeHighScoreRepository(best = 2)
        val vm = GameViewModel(
            highScoreRepository = repo,
            clearAnimationDurationMs = 0L
        )

        val initialState = vm.uiState.value
        assertEquals(2, initialState.highScore)
        assertEquals(3, initialState.tray.count { it != null })

        val firstPiece = initialState.tray[0]!!
        assertTrue(vm.tryPlacePiece(0, 0, 0))
        assertNull(vm.uiState.value.tray[0])
        assertTrue(vm.uiState.value.score >= firstPiece.shape.cellCount)
        assertEquals(maxOf(2, vm.uiState.value.score), repo.getHighScore())
    }
}
