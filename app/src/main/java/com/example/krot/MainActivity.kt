package com.example.krot

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// Первый экран: выбор сложности, кнопка "Играть" и таблица рекордов
class MainActivity : AppCompatActivity() {

    private lateinit var levelGroup: RadioGroup
    private lateinit var recordsText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        levelGroup = findViewById(R.id.levelGroup)
        recordsText = findViewById(R.id.recordsText)
        val playButton = findViewById<Button>(R.id.playButton)

        playButton.setOnClickListener {
            // Узнаём, какая кнопка выбрана, и превращаем её в номер сложности
            val level = when (levelGroup.checkedRadioButtonId) {
                R.id.radioMedium -> 1
                R.id.radioHard -> 2
                else -> 0
            }
            // Открываем экран игры и передаём ему сложность
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("level", level)
            startActivity(intent)
        }
    }

    // onResume вызывается каждый раз, когда экран снова виден
    // (например, вернулись из игры), поэтому рекорды обновляем здесь
    override fun onResume() {
        super.onResume()
        showRecords()
    }

    private fun showRecords() {
        val easy = Records.getBest(this, 0)
        val medium = Records.getBest(this, 1)
        val hard = Records.getBest(this, 2)
        recordsText.text = "${getString(R.string.level_easy)}: $easy\n" +
                "${getString(R.string.level_medium)}: $medium\n" +
                "${getString(R.string.level_hard)}: $hard"
    }
}
