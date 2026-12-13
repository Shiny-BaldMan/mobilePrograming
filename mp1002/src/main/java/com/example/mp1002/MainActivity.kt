package com.example.mp1002

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.mp1002.databinding.ActivityMainBinding
import java.io.File
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private var year = 0
    private var month = 0   // 1~12
    private var day = 0

    // 내부 저장소(filesDir) 안에 날짜별 텍스트 파일로 보관한다: 2026_12_14.txt
    private val fileName get() = "${year}_${month}_${day}.txt"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        val today = Calendar.getInstance()
        select(today.get(Calendar.YEAR), today.get(Calendar.MONTH) + 1, today.get(Calendar.DAY_OF_MONTH))
        ui.calendar.setOnDateChangeListener { _, y, m, d -> select(y, m + 1, d) }
        ui.saveButton.setOnClickListener { save() }
        ui.deleteAllButton.setOnClickListener { confirmDeleteAll() }
    }

    private fun select(y: Int, m: Int, d: Int) {
        year = y; month = m; day = d
        ui.dateLabel.text = "${y}년 ${m}월 ${d}일"
        val text = readDiary()
        ui.diaryInput.setText(text ?: "")
        ui.saveButton.text = if (text == null) "저장하기" else "수정하기"
    }

    private fun readDiary(): String? = try {
        openFileInput(fileName).bufferedReader().use { it.readText().trim() }
    } catch (e: java.io.IOException) {
        null
    }

    private fun save() {
        openFileOutput(fileName, MODE_PRIVATE).use { it.write(ui.diaryInput.text.toString().toByteArray()) }
        ui.saveButton.text = "수정하기"
        Toast.makeText(this, "$year/$month/$day 일기를 저장했어요", Toast.LENGTH_SHORT).show()
    }

    private fun confirmDeleteAll() {
        AlertDialog.Builder(this)
            .setTitle("모든 일기 삭제")
            .setMessage("저장된 모든 날짜의 일기를 지울까요?")
            .setPositiveButton("삭제") { _, _ ->
                filesDir.listFiles()?.filter(File::isFile)?.forEach(File::delete)
                select(year, month, day)
                Toast.makeText(this, "모든 일기 파일을 삭제했어요", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("취소", null)
            .show()
    }
}
