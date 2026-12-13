package com.example.mp1404

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mp1404.databinding.ActivityMainBinding
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private val client = OkHttpClient()

    companion object {
        // 에뮬레이터 → PC 의 Spring Boot(8080). 실제 폰이면 PC 의 IP 로 바꾼다.
        private const val BASE_URL = "http://10.0.2.2:8080/game/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.startButton.setOnClickListener { start() }
        ui.guessButton.setOnClickListener { guess() }
        ui.numberInput.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) { guess(); true } else false
        }
    }

    private fun start() {
        get("start") { body ->
            ui.statusText.text = body
            ui.triesText.text = ""
            ui.numberInput.text.clear()
        }
    }

    private fun guess() {
        val number = ui.numberInput.text.toString().toIntOrNull()
        if (number == null || number !in 1..100) {
            ui.numberInput.error = "1~100 사이 숫자를 입력하세요"
            return
        }
        get("guess?number=$number") { body ->
            val r = JSONObject(body)
            ui.statusText.text = "$number → ${r.getString("message")}"
            ui.triesText.text = "시도 ${r.getInt("attempts")}회"
            ui.numberInput.text.clear()
            if (r.getBoolean("correct")) {
                Toast.makeText(this, "${r.getInt("attempts")}번 만에 정답!", Toast.LENGTH_LONG).show()
                ui.triesText.append("  ·  다음 확인부터 새 게임")
            }
        }
    }

    /** 서버에 GET 요청을 보내고, 성공하면 응답 본문을 UI 스레드에서 넘겨준다. */
    private fun get(path: String, onSuccess: (String) -> Unit) {
        val request = Request.Builder().url(BASE_URL + path).get().build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = runOnUiThread {
                ui.statusText.text = "서버 연결 실패!"
            }
            override fun onResponse(call: Call, response: Response) {
                val body = response.use { if (it.isSuccessful) it.body?.string() else null }
                runOnUiThread {
                    if (body == null) ui.statusText.text = "서버 오류"
                    else runCatching { onSuccess(body) }.onFailure { ui.statusText.text = "응답을 읽지 못했어요" }
                }
            }
        })
    }
}
