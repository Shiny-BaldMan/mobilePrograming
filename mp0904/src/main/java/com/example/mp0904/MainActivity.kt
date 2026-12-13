package com.example.mp0904

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mp0904.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private val cart = mutableListOf(
        Fruit("바나나", R.drawable.fruit1, 30),
        Fruit("키위", R.drawable.fruit2, 40),
        Fruit("딸기", R.drawable.fruit3, 60),
        Fruit("포도", R.drawable.fruit4, 80),
        Fruit("사과", R.drawable.fruit5, 100),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.fruitList.layoutManager = LinearLayoutManager(this)
        ui.fruitList.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        ui.fruitList.adapter = CartAdapter(cart) { updateTotal() }
        updateTotal()
    }

    private fun updateTotal() {
        val count = cart.sumOf { it.quantity }
        ui.total.text = "%,d원".format(cart.sumOf { it.subtotal })
        ui.count.text = "담은 개수 $count"
        ui.emptyText.visibility = if (cart.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }
}
