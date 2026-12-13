package com.example.mp0802

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.mp0802.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private val questions = intArrayOf(R.drawable.question1, R.drawable.question2, R.drawable.question3, R.drawable.question4, R.drawable.question5)
    private val amAnswers = intArrayOf(R.drawable.answer11, R.drawable.answer12, R.drawable.answer13, R.drawable.answer14, R.drawable.answer15)
    private val pmAnswers = intArrayOf(R.drawable.answer21, R.drawable.answer22, R.drawable.answer23, R.drawable.answer24, R.drawable.answer25)
    // 각 문제 시계가 가리키는 시각 (오전 기준)
    private val hours = intArrayOf(9, 2, 10, 11, 3)
    private val minutes = intArrayOf(15, 25, 35, 40, 10)
    private var question = 0
    private var afternoon = false
    private var solved = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        if (savedInstanceState == null) newQuestion() else {
            question = savedInstanceState.getInt("question")
            afternoon = savedInstanceState.getBoolean("afternoon")
            solved = savedInstanceState.getBoolean("solved")
            ui.resultText.text = savedInstanceState.getString("result")
            render()
        }
        ui.nextButton.setOnClickListener { newQuestion() }
        ui.clockButton.setOnClickListener {
            TimePickerDialog(this, R.style.ClockDialog, { _, hour, minute -> check(hour, minute) },
                if (afternoon) 12 else 0, 0, true).show()
        }
    }

    private fun newQuestion() {
        question = Random.nextInt(questions.size)
        afternoon = Random.nextBoolean()
        solved = false
        ui.resultText.text = ""
        render()
    }

    private fun check(hour: Int, minute: Int) {
        val target = hours[question] + if (afternoon) 12 else 0
        val picked = "%02d:%02d".format(hour, minute)
        if (hour == target && minute == minutes[question]) {
            solved = true
            ui.resultText.text = "$picked 정답이에요!"
            Toast.makeText(this, "맞았습니다", Toast.LENGTH_SHORT).show()
        } else {
            ui.resultText.text = "$picked 는 아니에요. 오전/오후도 확인해 보세요."
            Toast.makeText(this, "틀렸습니다", Toast.LENGTH_SHORT).show()
        }
        render()
    }

    private fun render() {
        ui.questionImage.setImageResource(questions[question])
        ui.periodImage.setImageResource(if (afternoon) R.drawable.time_pm else R.drawable.time_am)
        ui.periodImage.contentDescription = if (afternoon) "오후" else "오전"
        ui.answerImage.isVisible = solved
        if (solved) ui.answerImage.setImageResource((if (afternoon) pmAnswers else amAnswers)[question])
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("question", question)
        outState.putBoolean("afternoon", afternoon)
        outState.putBoolean("solved", solved)
        outState.putString("result", ui.resultText.text.toString())
        super.onSaveInstanceState(outState)
    }
}
