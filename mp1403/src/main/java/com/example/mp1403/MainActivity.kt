package com.example.mp1403

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.mp1403.databinding.ActivityMainBinding
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private val client = OkHttpClient()
    private var answer = newAnswer()
    private val history = mutableListOf<String>()

    companion object {
        // 에뮬레이터에서 10.0.2.2 는 PC(localhost)를 가리킨다. 실제 폰이면 PC 의 IP 로 바꾼다.
        // (WSL 에서 Apache+PHP+MariaDB 를 돌린다면 netsh portproxy 로 8000 포트를 넘겨 준다)
        private const val BASE_URL = "http://10.0.2.2:8000/number_baseball/"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        savedInstanceState?.let {
            answer = it.getIntArray("answer")!!.toList()
            history += it.getStringArrayList("history")!!
            ui.historyText.text = history.joinToString("\n")
        }
        ui.checkButton.setOnClickListener { check() }
        ui.guessInput.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) { check(); true } else false
        }
        ui.highScoreButton.setOnClickListener { loadHighScore() }
    }

    private fun newAnswer() = (0..9).shuffled().take(3)

    private fun check() {
        val name = ui.nameInput.text.toString().trim()
        if (name.isEmpty()) { ui.nameInput.error = "이름을 입력하세요"; return }
        val text = ui.guessInput.text.toString()
        if (text.length != 3 || text.toSet().size != 3) {
            ui.guessInput.error = "서로 다른 숫자 3개를 입력하세요"
            return
        }
        val guess = text.map { it.digitToInt() }
        val strike = guess.indices.count { guess[it] == answer[it] }
        val ball = guess.count { it in answer } - strike
        val result = when {
            strike == 3 -> "3 스트라이크! 정답"
            strike == 0 && ball == 0 -> "아웃!"
            else -> "$strike 스트라이크 $ball 볼"
        }
        history += "${history.size + 1}. $text → $result"
        ui.resultText.text = result
        ui.historyText.text = history.joinToString("\n")
        ui.guessInput.text.clear()
        if (strike == 3) {
            val tries = history.size
            toast("${tries}번 만에 맞혔어요! 기록을 보내는 중...")
            saveScore(name, tries)
            answer = newAnswer()
            history.clear()
        }
    }

    private fun saveScore(player: String, attempts: Int) {
        val form = FormBody.Builder().add("player", player).add("attempts", attempts.toString()).build()
        val request = Request.Builder().url(BASE_URL + "save_score.php").post(form).build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = runOnUiThread { toast("서버에 기록을 보내지 못했어요") }
            override fun onResponse(call: Call, response: Response) {
                val ok = response.use { it.isSuccessful }
                runOnUiThread { toast(if (ok) "기록 저장 완료!" else "서버 오류로 저장하지 못했어요") }
            }
        })
    }

    private fun loadHighScore() {
        val request = Request.Builder().url(BASE_URL + "get_high_score.php").get().build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = runOnUiThread { toast("서버에 연결할 수 없어요") }
            override fun onResponse(call: Call, response: Response) {
                val body = response.use { it.body?.string().orEmpty() }
                val message = runCatching {
                    val obj = JSONObject(body)
                    if (!obj.has("player_name")) "아직 저장된 기록이 없어요"
                    else "최고 기록: ${obj.getString("player_name")} - ${obj.getInt("attempts")}번"
                }.getOrDefault("서버 응답을 읽지 못했어요")
                runOnUiThread { ui.resultText.text = message }
            }
        })
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putIntArray("answer", answer.toIntArray())
        outState.putStringArrayList("history", ArrayList(history))
        super.onSaveInstanceState(outState)
    }
}
