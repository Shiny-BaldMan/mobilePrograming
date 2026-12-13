package com.example.mp0801

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.mp0801.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private val pizzaNames = arrayOf("마르게리타 피자", "불고기 피자", "양송이 피자", "하와이안 피자")
    private val pizzaImages = intArrayOf(R.drawable.pizza1, R.drawable.pizza2, R.drawable.pizza3, R.drawable.pizza4)
    private val toppingNames = arrayOf("양송이", "불고기", "바질", "베이컨", "해물")
    private var pizza = -1
    private var toppings = BooleanArray(5)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        savedInstanceState?.let {
            pizza = it.getInt("pizza", -1)
            toppings = it.getBooleanArray("toppings") ?: BooleanArray(5)
            ui.deliveryBox.isVisible = it.getBoolean("delivering")
        }
        render()
        ui.pizzaButton.setOnClickListener { choosePizza() }
        ui.toppingButton.setOnClickListener { chooseToppings() }
        ui.orderButton.setOnClickListener { confirmOrder() }
    }

    private fun choosePizza() {
        var picked = if (pizza < 0) 0 else pizza
        AlertDialog.Builder(this)
            .setIcon(R.drawable.icon_pizza)
            .setTitle("어떤 피자를 주문할까요?")
            .setSingleChoiceItems(pizzaNames, picked) { _, which ->
                picked = which
                toast(pizzaNames[which])
            }
            .setPositiveButton("선택") { _, _ ->
                pizza = picked
                toppings = BooleanArray(5)
                ui.deliveryBox.isVisible = false
                render()
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun chooseToppings() {
        val draft = toppings.copyOf()
        AlertDialog.Builder(this)
            .setIcon(R.drawable.icon_pizza)
            .setTitle("추가할 토핑을 골라 주세요")
            .setMultiChoiceItems(toppingNames, draft) { _, which, checked ->
                draft[which] = checked
                toast(toppingNames[which] + if (checked) " 추가" else " 빼기")
            }
            .setPositiveButton("적용") { _, _ ->
                toppings = draft
                render()
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun confirmOrder() {
        AlertDialog.Builder(this)
            .setIcon(R.drawable.icon_pizza)
            .setTitle("주문 확인")
            .setMessage("${pizzaNames[pizza]}${toppingSummary()}\n이대로 주문할까요?")
            .setPositiveButton("주문") { _, _ -> ui.deliveryBox.isVisible = true }
            .setNegativeButton("아니오", null)
            .show()
    }

    private fun render() {
        val chosen = pizza >= 0
        ui.emptyPlate.isVisible = !chosen
        ui.pizzaImage.isVisible = chosen
        ui.toppingButton.isEnabled = chosen
        ui.orderButton.isEnabled = chosen
        ui.pizzaName.text = if (chosen) pizzaNames[pizza] else "아직 고른 피자가 없어요"
        if (chosen) ui.pizzaImage.setImageResource(pizzaImages[pizza])
        listOf(ui.topping0, ui.topping1, ui.topping2, ui.topping3, ui.topping4).forEachIndexed { i, view ->
            view.isVisible = chosen && toppings[i]
        }
        ui.toppingText.text = if (chosen) "토핑: " + toppingSummary().ifEmpty { "없음" }.trimStart(' ', '+') else ""
    }

    private fun toppingSummary(): String {
        val names = toppingNames.filterIndexed { i, _ -> toppings[i] }
        return if (names.isEmpty()) "" else " + " + names.joinToString(", ")
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("pizza", pizza)
        outState.putBooleanArray("toppings", toppings)
        outState.putBoolean("delivering", ui.deliveryBox.isVisible)
        super.onSaveInstanceState(outState)
    }
}
