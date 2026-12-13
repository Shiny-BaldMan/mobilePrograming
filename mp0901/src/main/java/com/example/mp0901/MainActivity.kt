package com.example.mp0901

import android.os.Bundle
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.mp0901.databinding.ActivityMainBinding
import com.example.mp0901.databinding.DialogCatBinding

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private lateinit var adapter: CatAdapter
    private val cats = arrayListOf(
        Cat("아비시니안", "활발하고 온순한 성격", "3~5kg", R.drawable.abyssinian),
        Cat("샴", "놀기 좋아하고 온순한 성격", "3.6~5.4kg", R.drawable.siamese),
        Cat("앙고라", "예민하고 상냥한 성격", "3.7~7kg", R.drawable.angora),
        Cat("랙돌", "느긋하고 온순한 성격", "5~9kg", R.drawable.regdol),
        Cat("벵갈", "충성심 강하고 상냥한 성격", "5~8kg", R.drawable.bengal),
        Cat("스핑크스", "활발하고 사교성 좋은 성격", "4~5kg", R.drawable.sphinx),
        Cat("페르시안", "조용하고 온순한 성격", "3.6~5.4kg", R.drawable.persian),
    )
    private var addedCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        adapter = CatAdapter(cats)
        ui.catList.adapter = adapter
        ui.catList.setOnItemClickListener { _, _, position, _ ->
            val cat = cats[position]
            ui.selectedText.text = "선택: ${cat.name}"
            Toast.makeText(this, "${cat.name} - ${cat.character}", Toast.LENGTH_SHORT).show()
        }
        ui.addButton.setOnClickListener {
            addedCount++
            cats.add(Cat("러시안블루 $addedCount", "온순하고 애교 많은 성격", "3.5~5kg", R.drawable.russianblue))
            adapter.notifyDataSetChanged()
            ui.catList.smoothScrollToPosition(cats.lastIndex)
        }
        ui.editButton.setOnClickListener { selected()?.let { showDialog(it, editing = true) } }
        ui.deleteButton.setOnClickListener { selected()?.let { showDialog(it, editing = false) } }
    }

    private fun selected(): Int? {
        val pos = ui.catList.checkedItemPosition
        if (pos == ListView.INVALID_POSITION || pos !in cats.indices) {
            Toast.makeText(this, "먼저 고양이를 선택하세요", Toast.LENGTH_SHORT).show()
            return null
        }
        return pos
    }

    private fun showDialog(position: Int, editing: Boolean) {
        val cat = cats[position]
        val box = DialogCatBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this).setView(box.root).create()
        box.dialogTitle.text = cat.name
        box.deleteMessage.isVisible = !editing
        box.weightBox.isVisible = editing
        box.okButton.text = if (editing) "수정" else "삭제"
        box.cancelButton.setOnClickListener { dialog.dismiss() }
        box.okButton.setOnClickListener {
            if (editing) {
                val kg = box.weightInput.text.toString().trim()
                if (kg.isEmpty()) {
                    box.weightInput.error = "몸무게를 입력하세요"
                    return@setOnClickListener
                }
                cats[position] = cat.copy(weight = "${kg}kg")
            } else {
                cats.removeAt(position)
                ui.catList.clearChoices()
                ui.selectedText.text = "${cat.name} 항목을 지웠어요."
            }
            adapter.notifyDataSetChanged()
            dialog.dismiss()
        }
        dialog.show()
    }
}
