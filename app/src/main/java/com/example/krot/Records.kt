package com.example.krot

import android.content.Context

// Рекорды храним в SharedPreferences: это маленький файл "ключ = значение",
// он не стирается после закрытия приложения.
// Для каждой сложности свой рекорд: ключи best_0, best_1, best_2.
object Records {

    private const val FILE_NAME = "records"

    fun getBest(context: Context, level: Int): Int {
        val prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        return prefs.getInt("best_$level", 0)
    }

    // Сохраняет очки, если они больше старого рекорда.
    // Возвращает true, если поставлен новый рекорд.
    fun saveIfBest(context: Context, level: Int, score: Int): Boolean {
        if (score <= getBest(context, level)) {
            return false
        }
        val prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt("best_$level", score).apply()
        return true
    }
}
