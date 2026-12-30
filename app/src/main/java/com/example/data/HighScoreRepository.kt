package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.game.model.GameMode

/**
 * Giao diện lưu trữ điểm cao nhất ngoại tuyến riêng cho từng chế độ chơi.
 */
interface HighScoreRepository {
    fun getHighScore(mode: GameMode): Int
    fun saveHighScore(mode: GameMode, score: Int)
    fun getAllHighScores(): Map<GameMode, Int> =
        GameMode.entries.associateWith { getHighScore(it) }
}

/**
 * Lưu điểm cao nhất riêng cho từng chế độ (Dễ, Trung bình, Khó) bằng SharedPreferences chuẩn của Android,
 * không cần thư viện ngoài và giữ lại dữ liệu khi tắt ứng dụng.
 */
class SharedPrefsHighScoreRepository(context: Context) : HighScoreRepository {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun getHighScore(mode: GameMode): Int {
        return prefs.getInt(keyFor(mode), 0).coerceAtLeast(0)
    }

    override fun saveHighScore(mode: GameMode, score: Int) {
        val current = getHighScore(mode)
        if (score > current) {
            prefs.edit().putInt(keyFor(mode), score).apply()
        }
    }

    override fun getAllHighScores(): Map<GameMode, Int> {
        return GameMode.entries.associateWith { getHighScore(it) }
    }

    private fun keyFor(mode: GameMode): String = "${KEY_HIGH_SCORE_PREFIX}_${mode.storageKey}"

    companion object {
        private const val PREFS_NAME = "xep_khoi_sen_prefs"
        private const val KEY_HIGH_SCORE_PREFIX = "high_score"
    }
}
