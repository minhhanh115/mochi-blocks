package com.example.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Giao diện lưu trữ điểm cao nhất ngoại tuyến.
 */
interface HighScoreRepository {
    fun getHighScore(): Int
    fun saveHighScore(score: Int)
}

/**
 * Lưu điểm cao nhất bằng SharedPreferences chuẩn của Android,
 * không cần thư viện ngoài và giữ lại dữ liệu khi tắt ứng dụng.
 */
class SharedPrefsHighScoreRepository(context: Context) : HighScoreRepository {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun getHighScore(): Int {
        return prefs.getInt(KEY_HIGH_SCORE, 0).coerceAtLeast(0)
    }

    override fun saveHighScore(score: Int) {
        val current = getHighScore()
        if (score > current) {
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "xep_khoi_sen_prefs"
        private const val KEY_HIGH_SCORE = "high_score"
    }
}
