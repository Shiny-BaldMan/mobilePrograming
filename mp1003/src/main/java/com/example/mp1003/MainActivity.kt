package com.example.mp1003

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mp1003.databinding.ActivityMainBinding
import java.io.File

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private var pictures: List<File> = emptyList()
    private var index = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        index = savedInstanceState?.getInt("index") ?: 0
        ui.prevButton.setOnClickListener { move(-1) }
        ui.nextButton.setOnClickListener { move(+1) }
    }

    override fun onResume() {
        super.onResume()
        // 앱 전용 외부 저장소: /sdcard/Android/data/<패키지>/files/MyFileStorage
        val folder = getExternalFilesDir("MyFileStorage")
        pictures = folder?.listFiles { f -> f.extension.lowercase() in setOf("jpg", "jpeg", "png") }
            ?.sortedBy { it.name } ?: emptyList()
        ui.prevButton.isEnabled = pictures.size > 1
        ui.nextButton.isEnabled = pictures.size > 1
        if (pictures.isEmpty()) {
            ui.picture.setImageDrawable(null)
            ui.counter.text = "0 / 0"
            ui.fileInfo.text = "사진이 없어요. 아래 폴더에 jpg/png 파일을 넣어 주세요.\n${folder?.absolutePath}"
        } else {
            index = index.coerceIn(0, pictures.lastIndex)
            show()
        }
    }

    private fun move(step: Int) {
        if (pictures.isEmpty()) return
        index = (index + step + pictures.size) % pictures.size   // 처음과 끝이 이어진다
        show()
    }

    private fun show() {
        val file = pictures[index]
        ui.picture.setImageBitmap(BitmapFactory.decodeFile(file.absolutePath))
        ui.counter.text = "${index + 1} / ${pictures.size}"
        ui.fileInfo.text = file.name
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("index", index)
        super.onSaveInstanceState(outState)
    }
}
