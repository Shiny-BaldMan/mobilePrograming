package com.example.mp0803

import kotlin.math.round

/** 화면과 분리된 계산기 상태. 다이얼로그를 다시 열어도 값이 유지된다. */
class Calculator {
    var entry = ""
        private set
    var history = ""
        private set
    private var stored: Double? = null
    private var operator: String? = null
    private var fresh = true

    fun digit(d: String) {
        entry = if (fresh || entry == "0") d else entry + d
        fresh = false
    }

    fun dot() {
        if (fresh) { entry = "0."; fresh = false }
        else if (!entry.contains('.')) entry += "."
    }

    fun back() {
        if (!fresh && entry.isNotEmpty()) entry = entry.dropLast(1)
    }

    fun clearEntry() { entry = ""; fresh = true }

    fun clearAll() {
        entry = ""; history = ""; stored = null; operator = null; fresh = true
    }

    fun operator(op: String) {
        val value = entry.toDoubleOrNull()
        if (stored == null) stored = value ?: 0.0
        else if (!fresh && value != null) stored = apply(stored!!, value)
        operator = op
        history = "${format(stored!!)} $op"
        entry = ""
        fresh = true
    }

    fun equal() {
        val left = stored ?: return
        val op = operator ?: return
        val right = entry.toDoubleOrNull() ?: left
        val result = apply(left, right)
        history = "${format(left)} $op ${format(right)} ="
        entry = format(result)
        stored = null
        operator = null
        fresh = true
    }

    private fun apply(a: Double, b: Double): Double {
        val r = when (operator) {
            "+" -> a + b
            "-" -> a - b
            "×" -> a * b
            else -> if (b == 0.0) Double.NaN else a / b
        }
        return if (r.isNaN()) r else round(r * 1e9) / 1e9
    }

    private fun format(v: Double): String = when {
        v.isNaN() -> "0으로 나눌 수 없음"
        v % 1.0 == 0.0 -> v.toLong().toString()
        else -> v.toString()
    }
}
