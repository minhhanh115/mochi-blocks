package com.example

import com.example.data.HighScoreRepository
import com.example.game.GameViewModel
import com.example.game.logic.GameEngine
import com.example.game.model.BlockColor
import com.example.game.model.BlockShapes
import com.example.game.model.GameMode
import com.example.game.model.TrayPiece
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    private class FakeHighScoreRepository(
        initial: Map<GameMode, Int> = emptyMap()
    ) : HighScoreRepository {
        private val scores = initial.toMutableMap()
        override fun getHighScore(mode: GameMode): Int = scores[mode] ?: 0
        override fun saveHighScore(mode: GameMode, score: Int) {
            if (score > getHighScore(mode)) {
                scores[mode] = score
            }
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
    fun `difficulty levels scale at 500, 300, and 150 points and increase complex and large weights`() {
        assertEquals(0, GameMode.EASY.difficultyLevelForScore(499))
        assertEquals(1, GameMode.EASY.difficultyLevelForScore(500))
        assertEquals(0, GameMode.MEDIUM.difficultyLevelForScore(299))
        assertEquals(1, GameMode.MEDIUM.difficultyLevelForScore(300))
        assertEquals(0, GameMode.HARD.difficultyLevelForScore(149))
        assertEquals(1, GameMode.HARD.difficultyLevelForScore(150))

        val easyStart = BlockShapes.weightsFor(GameMode.EASY, 0)
        val easyLater = BlockShapes.weightsFor(GameMode.EASY, 4)
        val hardStart = BlockShapes.weightsFor(GameMode.HARD, 0)

        // Easy starts mostly tiny/small
        assertTrue(easyStart.tinyWeight + easyStart.smallWeight > easyStart.complexWeight + easyStart.largeWeight)
        // Difficulty ramp increases complex + large share
        assertTrue(easyLater.complexWeight + easyLater.largeWeight > easyStart.complexWeight + easyStart.largeWeight)
        // Hard starts with strong large block weight right from score 0
        assertTrue(hardStart.largeWeight > easyStart.largeWeight)
    }

    @Test
    fun `new tray always includes at least one placeable block whenever a 1x1 slot exists`() {
        val engine = GameEngine(Random(42))
        // Checkerboard board where ONLY 1x1 blocks can fit anywhere
        val tightBoard = List(GameEngine.BOARD_SIZE) { r ->
            List(GameEngine.BOARD_SIZE) { c ->
                if ((r + c) % 2 == 0) BlockColor.MOCHI_MINT else null
            }
        }
        assertTrue(engine.hasSpaceForSingleCell(tightBoard))

        repeat(50) {
            val tray = engine.generateTray(tightBoard, GameMode.HARD, difficultyLevel = 5)
            val placeable = engine.findPlaceableIndices(tightBoard, tray)
            assertTrue("Expected at least one placeable piece on non-full board", placeable.isNotEmpty())
        }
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
    fun `viewModel starts at mode selection and persists high scores separately per mode`() {
        val repo = FakeHighScoreRepository(
            mapOf(
                GameMode.EASY to 2,
                GameMode.MEDIUM to 25,
                GameMode.HARD to 100
            )
        )
        val vm = GameViewModel(
            highScoreRepository = repo,
            clearAnimationDurationMs = 0L
        )

        // Starts on Mode Selection screen
        assertNull(vm.uiState.value.selectedMode)
        assertEquals(2, vm.uiState.value.highScoresByMode[GameMode.EASY])
        assertEquals(25, vm.uiState.value.highScoresByMode[GameMode.MEDIUM])
        assertEquals(100, vm.uiState.value.highScoresByMode[GameMode.HARD])

        // Select Easy mode and place first piece
        vm.selectMode(GameMode.EASY)
        assertEquals(GameMode.EASY, vm.uiState.value.selectedMode)
        assertEquals(2, vm.uiState.value.highScore)
        val firstPiece = vm.uiState.value.tray[0]!!
        assertTrue(vm.tryPlacePiece(0, 0, 0))
        assertNull(vm.uiState.value.tray[0])
        assertTrue(vm.uiState.value.score >= firstPiece.shape.cellCount)
        assertEquals(maxOf(2, vm.uiState.value.score), repo.getHighScore(GameMode.EASY))
        // Medium and Hard high scores remain untouched
        assertEquals(25, repo.getHighScore(GameMode.MEDIUM))
        assertEquals(100, repo.getHighScore(GameMode.HARD))

        // Return to mode selection refreshes menu state
        vm.returnToModeSelection()
        assertNull(vm.uiState.value.selectedMode)
        assertEquals(repo.getHighScore(GameMode.EASY), vm.uiState.value.highScoresByMode[GameMode.EASY])
    }

    @Test
    fun `crossing a mode milestone triggers celebration once per game while preserving board and score`() {
        val repo = FakeHighScoreRepository()
        val vm = GameViewModel(
            highScoreRepository = repo,
            engine = GameEngine(Random(7)),
            clearAnimationDurationMs = 0L
        )
        vm.selectMode(GameMode.HARD) // Milestone every 150 points

        var celebrationTriggered = false
        var safetyCounter = 0
        while (!celebrationTriggered && !vm.uiState.value.isGameOver && safetyCounter < 200) {
            safetyCounter++
            val state = vm.uiState.value
            val placed = placeFirstAvailablePiece(vm, state.board, state.tray)
            if (!placed) break
            val after = vm.uiState.value
            if (after.activeMilestoneCelebration != null) {
                celebrationTriggered = true
                assertEquals(150, after.activeMilestoneCelebration!!.milestoneScore)
                assertTrue(after.score >= 150)
                val boardBeforeDismiss = after.board
                val scoreBeforeDismiss = after.score
                vm.dismissMilestoneCelebration()
                assertNull(vm.uiState.value.activeMilestoneCelebration)
                assertEquals(boardBeforeDismiss, vm.uiState.value.board)
                assertEquals(scoreBeforeDismiss, vm.uiState.value.score)
                assertTrue(150 in vm.uiState.value.shownMilestones)
            }
        }

        // If milestone 150 was reached, another placement below 300 must NOT re-trigger 150
        if (celebrationTriggered && !vm.uiState.value.isGameOver) {
            val state = vm.uiState.value
            placeFirstAvailablePiece(vm, state.board, state.tray)
            if (vm.uiState.value.score < 300) {
                assertNull(vm.uiState.value.activeMilestoneCelebration)
            }
        }
    }

    private fun placeFirstAvailablePiece(
        vm: GameViewModel,
        board: List<List<BlockColor?>>,
        tray: List<TrayPiece?>
    ): Boolean {
        val engine = GameEngine()
        for (i in tray.indices) {
            val piece = tray[i] ?: continue
            for (r in 0 until GameEngine.BOARD_SIZE) {
                for (c in 0 until GameEngine.BOARD_SIZE) {
                    if (engine.canPlace(board, piece.shape, r, c)) {
                        return vm.tryPlacePiece(i, r, c)
                    }
                }
            }
        }
        return false
    }
}
