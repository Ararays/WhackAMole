package com.example.krot

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

// Второй экран: само игровое поле 3x3
class GameActivity : AppCompatActivity() {

    companion object {
        const val GAME_TIME = 30_000L // длина игры: 30 секунд в миллисекундах
    }

    private lateinit var scoreText: TextView
    private lateinit var timeText: TextView

    private val moles = ArrayList<ImageView>()      // 9 картинок кротов
    private var moleUp = BooleanArray(9)            // какой крот сейчас вылез
    private val hideTasks = arrayOfNulls<Runnable>(9) // задачи "спрятать крота"

    // Handler позволяет выполнить код с задержкой в главном потоке
    private val handler = Handler(Looper.getMainLooper())
    private var timer: CountDownTimer? = null

    private var level = 0
    private var spawnDelay = 1000L // как часто вылезает новый крот
    private var showTime = 1000L   // сколько крот сидит снаружи

    private var score = 0          // попадания (1 крот = 1 очко)
    private var misses = 0         // нажатия мимо
    private var timeLeft = GAME_TIME
    private var gameOver = false

    // Задача, которая каждые spawnDelay мс показывает нового крота
    // и сама себя запускает заново
    private val spawnTask = object : Runnable {
        override fun run() {
            showRandomMole()
            handler.postDelayed(this, spawnDelay)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        scoreText = findViewById(R.id.scoreText)
        timeText = findViewById(R.id.timeText)

        // Сложность пришла из меню. Чем сложнее, тем быстрее кроты
        level = intent.getIntExtra("level", 0)
        when (level) {
            0 -> { spawnDelay = 1000L; showTime = 1100L }
            1 -> { spawnDelay = 750L; showTime = 800L }
            2 -> { spawnDelay = 550L; showTime = 600L }
        }

        // Если экран пересоздан после поворота, достаём сохранённое состояние
        if (savedInstanceState != null) {
            score = savedInstanceState.getInt("score")
            misses = savedInstanceState.getInt("misses")
            timeLeft = savedInstanceState.getLong("timeLeft")
            moleUp = savedInstanceState.getBooleanArray("moleUp") ?: BooleanArray(9)
        }

        createHoles()
        updateTexts()
    }

    // Создаём 9 клеток поля из шаблона item_hole.xml
    private fun createHoles() {
        val grid = findViewById<GridLayout>(R.id.grid)
        for (i in 0 until 9) {
            val cell = LayoutInflater.from(this).inflate(R.layout.item_hole, grid, false)

            // Клетка занимает 1/3 ширины и 1/3 высоты поля (вес 1f)
            val params = GridLayout.LayoutParams(
                GridLayout.spec(i / 3, 1f), // строка
                GridLayout.spec(i % 3, 1f)  // столбец
            )
            params.width = 0
            params.height = 0
            grid.addView(cell, params)

            val mole = cell.findViewById<ImageView>(R.id.mole)
            moles.add(mole)
            // Если крот был снаружи до поворота, сразу показываем его
            if (moleUp[i]) {
                mole.visibility = View.VISIBLE
            }

            cell.setOnClickListener { onHoleClick(i) }
        }
    }

    // Игра идёт, только пока экран виден
    override fun onResume() {
        super.onResume()
        if (!gameOver) {
            startGame()
        }
    }

    // Экран скрылся (свернули, поворот) - всё останавливаем
    override fun onPause() {
        super.onPause()
        stopGame()
    }

    // Сохраняем состояние перед поворотом экрана
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("score", score)
        outState.putInt("misses", misses)
        outState.putLong("timeLeft", timeLeft)
        outState.putBooleanArray("moleUp", moleUp)
    }

    private fun startGame() {
        // Таймер обратного отсчёта, тикает каждые 100 мс
        timer = object : CountDownTimer(timeLeft, 100) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeft = millisUntilFinished
                updateTexts()
            }

            override fun onFinish() {
                timeLeft = 0
                finishGame()
            }
        }
        timer?.start()

        handler.postDelayed(spawnTask, spawnDelay)

        // Кроты, которые остались снаружи после поворота, тоже должны спрятаться
        for (i in 0 until 9) {
            if (moleUp[i]) {
                scheduleHide(i)
            }
        }
    }

    private fun stopGame() {
        timer?.cancel()
        // Удаляем все отложенные задачи: и появление, и прятание кротов
        handler.removeCallbacksAndMessages(null)
    }

    private fun showRandomMole() {
        // Собираем номера пустых лунок
        val free = ArrayList<Int>()
        for (i in 0 until 9) {
            if (!moleUp[i]) {
                free.add(i)
            }
        }
        if (free.isEmpty()) {
            return
        }

        val i = free.random()
        moleUp[i] = true

        // Анимация: крот "вырастает" из лунки снизу вверх
        val mole = moles[i]
        mole.pivotY = mole.height * 0.8f // точка, от которой растём (центр лунки)
        mole.scaleY = 0f
        mole.visibility = View.VISIBLE
        mole.animate().scaleY(1f).setDuration(150).start()

        scheduleHide(i)
    }

    // Через showTime мс крот сам спрячется, если по нему не попали
    private fun scheduleHide(i: Int) {
        val task = Runnable { hideMole(i) }
        hideTasks[i] = task
        handler.postDelayed(task, showTime)
    }

    private fun hideMole(i: Int) {
        moleUp[i] = false
        // Отменяем старую задачу прятания, чтобы она не спрятала следующего крота
        hideTasks[i]?.let { handler.removeCallbacks(it) }
        hideTasks[i] = null

        val mole = moles[i]
        mole.animate().scaleY(0f).setDuration(150).withEndAction {
            // Пока шла анимация, в эту лунку мог вылезти новый крот
            if (!moleUp[i]) {
                mole.visibility = View.INVISIBLE
            }
        }.start()
    }

    private fun onHoleClick(i: Int) {
        if (gameOver) {
            return
        }
        if (moleUp[i]) {
            score++        // попал
            hideMole(i)
        } else {
            misses++       // нажал на пустую лунку
        }
        updateTexts()
    }

    private fun updateTexts() {
        scoreText.text = getString(R.string.score, score)
        // Округляем вверх, чтобы не показывать "0", пока время ещё есть
        val seconds = ((timeLeft + 999) / 1000).toInt()
        timeText.text = getString(R.string.time, seconds)
    }

    private fun finishGame() {
        if (gameOver) {
            return
        }
        gameOver = true
        stopGame()

        val newRecord = Records.saveIfBest(this, level, score)

        // Открываем экран результата и передаём туда цифры
        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("level", level)
        intent.putExtra("score", score)
        intent.putExtra("misses", misses)
        intent.putExtra("newRecord", newRecord)
        startActivity(intent)
        finish() // закрываем игру, чтобы кнопка "Назад" не вернула на пустое поле
    }
}
