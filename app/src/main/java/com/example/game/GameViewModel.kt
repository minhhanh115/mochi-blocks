package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.HighScoreRepository
import com.example.game.logic.GameEngine
import com.example.game.model.BlockColor
import com.example.game.model.GameUiState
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
 * ViewModel tách hoàn toàn logic trò chơi Mochi Blocks khỏi giao diện Jetpack Compose.
 */
class GameViewModel(
    private val highScoreRepository: HighScoreRepository,
    private val engine: GameEngine = GameEngine(),
    private val clearAnimationDurationMs: Long = DEFAULT_CLEAR_ANIMATION_MS
) : ViewModel() {

    private var feedbackCounter = 0L
    private var pendingClearJob: Job? = null
    private var pendingPostClearBoard: List<List<BlockColor?>>? = null

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private fun createInitialState(): GameUiState {
        val board = engine.createEmptyBoard()
        val tray: List<TrayPiece?> = engine.generateTray()
        val highScore = highScoreRepository.getHighScore()
        val placeable = engine.findPlaceableIndices(board, tray)
        return GameUiState(
            board = board,
            tray = tray,
            placeableTrayIndices = placeable,
            score = 0,
            highScore = highScore,
            isNewRecord = false,
            consecutiveClears = 0,
            clearingCells = emptyList(),
            lastFeedback = null,
            isGameOver = placeable.isEmpty()
        )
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
        // Nếu đang có hiệu ứng xóa hàng từ lượt trước chưa kết thúc, hoàn tất ngay để tránh xung đột.
        flushPendingClearIfAny()

        val currentState = _uiState.value
        if (currentState.isGameOver) return false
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
        if (brokeRecord) {
            highScoreRepository.saveHighScore(updatedHighScore)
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
            // Giữ các ô bị xóa trên lưới trong khoảng clearAnimationDurationMs để chạy hiệu ứng mờ dần.
            pendingPostClearBoard = outcome.boardAfterClear
            _uiState.update {
                it.copy(
                    board = outcome.boardAfterPlacement,
                    tray = updatedTray,
                    placeableTrayIndices = engine.findPlaceableIndices(outcome.boardAfterClear, updatedTray),
                    score = updatedScore,
                    highScore = updatedHighScore,
                    isNewRecord = it.isNewRecord || brokeRecord,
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
                engine.generateTray()
            } else {
                updatedTray
            }
            val placeable = engine.findPlaceableIndices(outcome.boardAfterClear, nextTray)
            _uiState.update {
                it.copy(
                    board = outcome.boardAfterClear,
                    tray = nextTray,
                    placeableTrayIndices = placeable,
                    score = updatedScore,
                    highScore = updatedHighScore,
                    isNewRecord = it.isNewRecord || brokeRecord,
                    consecutiveClears = outcome.newConsecutiveClears,
                    clearingCells = emptyList(),
                    lastFeedback = feedback,
                    isGameOver = placeable.isEmpty()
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
            val nextTray = if (state.tray.all { it == null }) {
                engine.generateTray()
            } else {
                state.tray
            }
            val placeable = engine.findPlaceableIndices(clearedBoard, nextTray)
            state.copy(
                board = clearedBoard,
                tray = nextTray,
                placeableTrayIndices = placeable,
                clearingCells = emptyList(),
                isGameOver = placeable.isEmpty()
            )
        }
    }

    /**
     * Bắt đầu ván mới và giữ nguyên điểm cao nhất đã lưu.
     */
    fun restartGame() {
        pendingClearJob?.cancel()
        pendingClearJob = null
        pendingPostClearBoard = null
        _uiState.value = createInitialState()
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
