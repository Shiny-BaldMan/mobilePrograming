package com.example.mp0803

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.mp0803.databinding.ActivityMainBinding
import com.example.mp0803.databinding.DialogCalculateBinding

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private val calc = Calculator()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.openButton.setOnClickListener { openCalculator() }
    }

    private fun openCalculator() {
        val pad = DialogCalculateBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this).setView(pad.root).create()
        fun refresh() {
            pad.historyText.text = calc.history
            pad.entryText.text = calc.entry
        }
        val digits = listOf(pad.num0, pad.num1, pad.num2, pad.num3, pad.num4, pad.num5, pad.num6, pad.num7, pad.num8, pad.num9)
        digits.forEachIndexed { n, button -> button.setOnClickListener { calc.digit(n.toString()); refresh() } }
        val ops = mapOf<View, String>(pad.plus to "+", pad.minus to "-", pad.times to "×", pad.divide to "÷")
        ops.forEach { (button, op) -> button.setOnClickListener { calc.operator(op); refresh() } }
        pad.dot.setOnClickListener { calc.dot(); refresh() }
        pad.back.setOnClickListener { calc.back(); refresh() }
        pad.clear.setOnClickListener { calc.clearEntry(); refresh() }
        pad.allClear.setOnClickListener { calc.clearAll(); refresh() }
        pad.equal.setOnClickListener { calc.equal(); refresh() }
        pad.closeButton.setOnClickListener { dialog.dismiss() }
        dialog.setOnDismissListener { ui.lastResult.text = if (calc.entry.isEmpty()) "" else "마지막 결과: ${calc.entry}" }
        refresh()
        dialog.show()
    }
}
