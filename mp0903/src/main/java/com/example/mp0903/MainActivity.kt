package com.example.mp0903

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mp0903.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private val cats = listOf(
        Cat("아비시니안", R.drawable.abyssinian),
        Cat("샴", R.drawable.siamese),
        Cat("앙고라", R.drawable.angora),
        Cat("랙돌", R.drawable.regdol),
        Cat("벵갈", R.drawable.bengal),
        Cat("스핑크스", R.drawable.sphinx),
        Cat("페르시안", R.drawable.persian),
        Cat("러시안블루", R.drawable.russianblue),
    )
    private var firstSelection = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.catSpinner.adapter = CatAdapter(cats)
        ui.catSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val cat = cats[position]
                ui.bigPhoto.setImageResource(cat.image)
                ui.bigPhoto.contentDescription = cat.name
                ui.caption.text = cat.name
                // 화면이 처음 열릴 때 자동으로 선택되는 것은 알리지 않는다
                if (firstSelection) firstSelection = false
                else Toast.makeText(this@MainActivity, cat.name, Toast.LENGTH_SHORT).show()
            }
            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
    }
}
