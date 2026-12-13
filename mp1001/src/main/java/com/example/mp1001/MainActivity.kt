package com.example.mp1001

import android.content.Context
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.mp1001.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private val prefs by lazy { getSharedPreferences("quiz_record", Context.MODE_PRIVATE) }
    private val digits = intArrayOf(
        R.drawable.num0, R.drawable.num1, R.drawable.num2, R.drawable.num3, R.drawable.num4,
        R.drawable.num5, R.drawable.num6, R.drawable.num7, R.drawable.num8, R.drawable.num9,
    )
    private var a = 0
    private var b = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        if (savedInstanceState == null) newQuestion() else {
            a = savedInstanceState.getInt("a"); b = savedInstanceState.getInt("b"); showQuestion()
        }
        showStats()
        ui.checkButton.setOnClickListener { check() }
        ui.answerInput.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) { check(); true } else false
        }
        ui.resetButton.setOnClickListener {
            prefs.edit { clear() }
            ui.board.setImageResource(R.drawable.bg_quiz)
            showStats()
        }
    }

    private fun check() {
        val answer = ui.answerInput.text.toString().toIntOrNull()
        if (answer == null) {
            ui.answerInput.error = "숫자를 입력하세요"
            return
        }
        val right = answer == a * b
        val total = prefs.getInt("total", 0) + 1
        val correct = prefs.getInt("correct", 0) + if (right) 1 else 0
        prefs.edit { putInt("total", total); putInt("correct", correct) }
        ui.board.setImageResource(if (right) R.drawable.bg_ok else R.drawable.bg_no)
        Toast.makeText(this, if (right) "맞았습니다" else "틀렸습니다 ($a × $b = ${a * b})", Toast.LENGTH_SHORT).show()
        showStats()
        newQuestion()
    }

    private fun newQuestion() {
        a = Random.nextInt(10)
        b = Random.nextInt(10)
        ui.answerInput.text.clear()
        showQuestion()
    }

    private fun showQuestion() {
        ui.left.setImageResource(digits[a])
        ui.right.setImageResource(digits[b])
        ui.question.contentDescription = "$a 곱하기 $b"
    }

    private fun showStats() {
        val total = prefs.getInt("total", 0)
        val correct = prefs.getInt("correct", 0)
        ui.stats.text = if (total == 0) "아직 푼 문제가 없어요"
        else "정답률 %.1f%% (%d / %d)".format(correct * 100.0 / total, correct, total)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("a", a); outState.putInt("b", b)
        super.onSaveInstanceState(outState)
    }
}
