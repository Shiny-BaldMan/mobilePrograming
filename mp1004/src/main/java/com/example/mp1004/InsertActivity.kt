package com.example.mp1004

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mp1004.databinding.ActivityInsertBinding
import java.util.Calendar

class InsertActivity : AppCompatActivity() {
    private lateinit var ui: ActivityInsertBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityInsertBinding.inflate(layoutInflater)
        setContentView(ui.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "기록 추가"
        if (savedInstanceState == null) setToday()
        ui.todayButton.setOnClickListener { setToday() }
        ui.calendarButton.setOnClickListener { pickDate() }
        ui.saveButton.setOnClickListener { save() }
        ui.listButton.setOnClickListener { finish() }
    }

    private fun setToday() {
        ui.dateText.text = Dates.format(Calendar.getInstance().time)
    }

    private fun pickDate() {
        val cal = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d ->
            ui.dateText.text = "%04d-%02d-%02d".format(y, m + 1, d)
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun save() {
        val purpose = ui.purposeInput.text.toString().trim()
        val money = ui.moneyInput.text.toString().toIntOrNull()
        if (purpose.isEmpty()) { ui.purposeInput.error = "용도를 입력하세요"; return }
        if (money == null || money <= 0) { ui.moneyInput.error = "금액을 입력하세요"; return }
        val category = if (ui.incomeRadio.isChecked) "수입" else "지출"
        val entry = Entry(0, category, purpose, ui.dateText.text.toString(), money, ui.memoInput.text.toString().trim())
        LedgerDb(this).use { it.insert(entry) }
        Toast.makeText(this, "저장했어요", Toast.LENGTH_SHORT).show()
        ui.purposeInput.text.clear()
        ui.moneyInput.text.clear()
        ui.memoInput.text.clear()
        ui.purposeInput.requestFocus()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
