package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.HighScoreRepository
import com.example.game.logic.GameEngine
import com.example.game.model.BlockColor
import com.example.game.model.GameMode
import com.example.game.model.GameUiState
import com.example.game.model.MilestoneCelebration
import com.example.game.model.PlacementPreview
import com.example.game.model.ScoreFeedback
import com.example.game.model.TrayPiece
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel tách hoàn toàn logic trò chơi Mochi Blocks khỏi giao diện Jetpack Compose,
 * quản lý 3 chế độ chơi (Dễ, Trung bình, Khó), chúc mừng mốc điểm duy nhất mỗi ván và lưu kỷ lục riêng.
 */
class GameViewModel(
    private val highScoreRepository: HighScoreRepository,
    private val engine: GameEngine = GameEngine(),
    private val clearAnimationDurationMs: Long = DEFAULT_CLEAR_ANIMATION_MS
) : ViewModel() {

    private var feedbackCounter = 0L
    private var pendingClearJob: Job? = null
    private var pendingPostClearBoard: List<List<BlockColor?>>? = null

    private val _uiState = MutableStateFlow(createMenuState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private fun createMenuState(): GameUiState {
        return GameUiState(
            selectedMode = null,
            highScoresByMode = highScoreRepository.getAllHighScores(),
            board = engine.createEmptyBoard(),
            tray = listOf(null, null, null),
            placeableTrayIndices = emptySet(),
            score = 0,
            highScore = 0,
            isNewRecord = false,
            difficultyLevel = 0,
            shownMilestones = emptySet(),
            activeMilestoneCelebration = null,
            consecutiveClears = 0,
            clearingCells = emptyList(),
            lastFeedback = null,
            isGameOver = false
        )
    }

    private fun createModeGameState(mode: GameMode): GameUiState {
        val board = engine.createEmptyBoard()
        val tray: List<TrayPiece?> = engine.generateTray(board = board, mode = mode, difficultyLevel = 0)
        val allHighScores = highScoreRepository.getAllHighScores()
        val modeHighScore = allHighScores[mode] ?: 0
        val placeable = engine.findPlaceableIndices(board, tray)
        return GameUiState(
            selectedMode = mode,
            highScoresByMode = allHighScores,
            board = board,
            tray = tray,
            placeableTrayIndices = placeable,
            score = 0,
            highScore = modeHighScore,
            isNewRecord = false,
            difficultyLevel = 0,
            shownMilestones = emptySet(),
            activeMilestoneCelebration = null,
            consecutiveClears = 0,
            clearingCells = emptyList(),
            lastFeedback = null,
            isGameOver = placeable.isEmpty()
        )
    }

    /**
     * Chọn chế độ chơi và bắt đầu ván mới.
     */
    fun selectMode(mode: GameMode) {
        pendingClearJob?.cancel()
        pendingClearJob = null
        pendingPostClearBoard = null
        _uiState.value = createModeGameState(mode)
    }

    /**
     * Quay lại màn hình chọn chế độ chơi và làm mới bảng kỷ lục của cả 3 chế độ.
     */
    fun returnToModeSelection() {
        pendingClearJob?.cancel()
        pendingClearJob = null
        pendingPostClearBoard = null
        _uiState.value = createMenuState()
    }

    /**
     * Đóng giao diện chúc mừng mốc điểm và tiếp tục ván chơi với nguyên bảng và điểm hiện tại.
     */
    fun dismissMilestoneCelebration() {
        _uiState.update { it.copy(activeMilestoneCelebration = null) }
    }

    /**
     * Tính toán vị trí bóng xem trước (ghost preview) khi người chơi kéo một khối qua lưới.
     */
    fun previewPlacement(trayIndex: Int, anchorRow: Int, anchorCol: Int): PlacementPreview? {
        val state = _uiState.value
        val piece = state.tray.getOrNull(trayIndex) ?: return null
        val effectiveBoard = pendingPostClearBoard ?: state.board
        return engine.computePreview(effectiveBoard, piece, anchorRow, anchorCol)
    }

    /**
     * Thử đặt khối ở vị trí [trayIndex] vào ô neo ([anchorRow], [anchorCol]).
     * Trả về true nếu đặt thành công.
     */
    fun tryPlacePiece(trayIndex: Int, anchorRow: Int, anchorCol: Int): Boolean {
        flushPendingClearIfAny()

        val currentState = _uiState.value
        val mode = currentState.selectedMode ?: return false
        if (currentState.isGameOver || currentState.activeMilestoneCelebration != null) return false
        val piece = currentState.tray.getOrNull(trayIndex) ?: return false

        val outcome = engine.placePiece(
            board = currentState.board,
            piece = piece,
            anchorRow = anchorRow,
            anchorCol = anchorCol,
            previousConsecutiveClears = currentState.consecutiveClears
        ) ?: return false

        val updatedScore = currentState.score + outcome.totalPointsEarned
        val brokeRecord = updatedScore > currentState.highScore
        val updatedHighScore = maxOf(currentState.highScore, updatedScore)
        val updatedHighScoresMap = if (brokeRecord) {
            highScoreRepository.saveHighScore(mode, updatedHighScore)
            currentState.highScoresByMode + (mode to updatedHighScore)
        } else {
            currentState.highScoresByMode
        }

        val newDifficultyLevel = mode.difficultyLevelForScore(updatedScore)
        var updatedShownMilestones = currentState.shownMilestones
        var newCelebration = currentState.activeMilestoneCelebration

        if (newDifficultyLevel > currentState.difficultyLevel) {
            val highestMilestoneScore = newDifficultyLevel * mode.difficultyStepScore
            if (highestMilestoneScore !in updatedShownMilestones) {
                val newlyReached = ((currentState.difficultyLevel + 1)..newDifficultyLevel)
                    .map { it * mode.difficultyStepScore }
                updatedShownMilestones = updatedShownMilestones + newlyReached
                newCelebration = MilestoneCelebration(
                    milestoneScore = highestMilestoneScore,
                    level = newDifficultyLevel,
                    mode = mode
                )
            }
        }

        val updatedTray = currentState.tray.toMutableList().apply {
            this[trayIndex] = null
        }

        val feedback = ScoreFeedback(
            id = ++feedbackCounter,
            totalDelta = outcome.totalPointsEarned,
            linesCleared = outcome.linesCleared,
            comboCount = outcome.comboCount,
            comboBonus = outcome.comboBonus
        )

        if (outcome.linesCleared > 0) {
            pendingPostClearBoard = outcome.boardAfterClear
            _uiState.update {
                it.copy(
                    board = outcome.boardAfterPlacement,
                    tray = updatedTray,
                    placeableTrayIndices = engine.findPlaceableIndices(outcome.boardAfterClear, updatedTray),
                    score = updatedScore,
                    highScore = updatedHighScore,
                    highScoresByMode = updatedHighScoresMap,
                    isNewRecord = it.isNewRecord || brokeRecord,
                    difficultyLevel = newDifficultyLevel,
                    shownMilestones = updatedShownMilestones,
                    activeMilestoneCelebration = newCelebration,
                    consecutiveClears = outcome.newConsecutiveClears,
                    clearingCells = outcome.clearingCells,
                    lastFeedback = feedback
                )
            }

            pendingClearJob = viewModelScope.launch {
                if (clearAnimationDurationMs > 0L) {
                    delay(clearAnimationDurationMs)
                }
                finalizeBoardAfterClear(outcome.boardAfterClear)
            }
        } else {
            val nextTray = if (updatedTray.all { it == null }) {
                engine.generateTray(
                    board = outcome.boardAfterClear,
                    mode = mode,
                    difficultyLevel = newDifficultyLevel
                )
            } else {
                updatedTray
            }
            val placeable = engine.findPlaceableIndices(outcome.boardAfterClear, nextTray)
            val gameOver = placeable.isEmpty()
            _uiState.update {
                it.copy(
                    board = outcome.boardAfterClear,
                    tray = nextTray,
                    placeableTrayIndices = placeable,
                    score = updatedScore,
                    highScore = updatedHighScore,
                    highScoresByMode = updatedHighScoresMap,
                    isNewRecord = it.isNewRecord || brokeRecord,
                    difficultyLevel = newDifficultyLevel,
                    shownMilestones = updatedShownMilestones,
                    activeMilestoneCelebration = if (gameOver) null else newCelebration,
                    consecutiveClears = outcome.newConsecutiveClears,
                    clearingCells = emptyList(),
                    lastFeedback = feedback,
                    isGameOver = gameOver
                )
            }
        }

        return true
    }

    private fun flushPendingClearIfAny() {
        val boardToApply = pendingPostClearBoard ?: return
        pendingClearJob?.cancel()
        pendingClearJob = null
        finalizeBoardAfterClear(boardToApply)
    }

    private fun finalizeBoardAfterClear(clearedBoard: List<List<BlockColor?>>) {
        pendingPostClearBoard = null
        pendingClearJob = null
        _uiState.update { state ->
            val mode = state.selectedMode ?: return@update state
            val nextTray = if (state.tray.all { it == null }) {
                engine.generateTray(
                    board = clearedBoard,
                    mode = mode,
                    difficultyLevel = state.difficultyLevel
                )
            } else {
                state.tray
            }
            val placeable = engine.findPlaceableIndices(clearedBoard, nextTray)
            val gameOver = placeable.isEmpty()
            state.copy(
                board = clearedBoard,
                tray = nextTray,
                placeableTrayIndices = placeable,
                clearingCells = emptyList(),
                activeMilestoneCelebration = if (gameOver) null else state.activeMilestoneCelebration,
                isGameOver = gameOver
            )
        }
    }

    /**
     * Bắt đầu ván mới trong chế độ đang chọn và giữ nguyên điểm cao nhất đã lưu.
     */
    fun restartGame() {
        val currentMode = _uiState.value.selectedMode ?: return
        pendingClearJob?.cancel()
        pendingClearJob = null
        pendingPostClearBoard = null
        _uiState.value = createModeGameState(currentMode)
    }

    companion object {
        const val DEFAULT_CLEAR_ANIMATION_MS = 340L

        fun factory(highScoreRepository: HighScoreRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
                        return GameViewModel(highScoreRepository = highScoreRepository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
        }
    }
}
