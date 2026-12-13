package com.example.mp1004

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.util.Pair
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mp1004.databinding.ActivityMainBinding
import com.google.android.material.datepicker.MaterialDatePicker
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private val adapter = EntryAdapter()
    private lateinit var from: String
    private lateinit var to: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.entryList.layoutManager = LinearLayoutManager(this)
        ui.entryList.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        ui.entryList.adapter = adapter

        // 처음에는 이번 달 1일 ~ 오늘을 보여준다
        val cal = Calendar.getInstance()
        to = savedInstanceState?.getString("to") ?: Dates.format(cal.time)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        from = savedInstanceState?.getString("from") ?: Dates.format(cal.time)

        ui.addButton.setOnClickListener { startActivity(Intent(this, InsertActivity::class.java)) }
        ui.searchButton.setOnClickListener { pickRange() }
    }

    override fun onResume() {
        super.onResume()
        search()   // 입력 화면에서 돌아오면 목록을 새로 읽는다
    }

    private fun pickRange() {
        val picker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("조회할 기간을 고르세요")
            .setSelection(Pair(Dates.utcMillis(from), Dates.utcMillis(to)))
            .build()
        picker.addOnPositiveButtonClickListener { range ->
            from = Dates.formatUtc(range.first)
            to = Dates.formatUtc(range.second)
            search()
        }
        picker.show(supportFragmentManager, "range")
    }

    private fun search() {
        val list = LedgerDb(this).use { it.between(from, to) }
        adapter.submit(list)
        val income = list.filter { it.category == "수입" }.sumOf { it.money }
        val expense = list.filter { it.category != "수입" }.sumOf { it.money }
        ui.rangeText.text = "$from ~ $to  (${list.size}건)"
        ui.summary.text = "수입 %,d  ·  지출 %,d  ·  잔액 %,d".format(income, expense, income - expense)
        ui.emptyText.visibility = if (list.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("from", from)
        outState.putString("to", to)
        super.onSaveInstanceState(outState)
    }
}

/** 날짜 문자열 변환 도우미. MaterialDatePicker 는 UTC 자정 기준 밀리초를 주고받는다. */
object Dates {
    private fun fmt(tz: TimeZone) = SimpleDateFormat("yyyy-MM-dd", Locale.KOREA).apply { timeZone = tz }
    fun format(date: java.util.Date): String = fmt(TimeZone.getDefault()).format(date)
    fun formatUtc(millis: Long): String = fmt(TimeZone.getTimeZone("UTC")).format(millis)
    fun utcMillis(text: String): Long = fmt(TimeZone.getTimeZone("UTC")).parse(text)!!.time
}
