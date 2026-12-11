package com.example.krot

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// Третий экран: очки, точность и рекорд
class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // Достаём данные, которые передал экран игры
        val level = intent.getIntExtra("level", 0)
        val score = intent.getIntExtra("score", 0)
        val misses = intent.getIntExtra("misses", 0)
        val newRecord = intent.getBooleanExtra("newRecord", false)

        // Точность = попадания / все нажатия * 100
        val taps = score + misses
        val accuracy = if (taps > 0) score * 100 / taps else 0

        findViewById<TextView>(R.id.resultScore).text = getString(R.string.result_score, score)
        findViewById<TextView>(R.id.resultAccuracy).text =
            getString(R.string.result_accuracy, accuracy, score, taps)
        findViewById<TextView>(R.id.resultBest).text =
            getString(R.string.best, Records.getBest(this, level))

        if (newRecord) {
            findViewById<TextView>(R.id.newRecordText).visibility = View.VISIBLE
        }

        // "Ещё раз" - новая игра на той же сложности
        findViewById<Button>(R.id.againButton).setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("level", level)
            startActivity(intent)
            finish()
        }

        // "В меню" - просто закрываем экран, под ним лежит меню
        findViewById<Button>(R.id.menuButton).setOnClickListener {
            finish()
        }
    }
}
