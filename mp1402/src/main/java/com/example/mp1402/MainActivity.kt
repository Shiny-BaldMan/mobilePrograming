package com.example.mp1402

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.example.mp1402.databinding.ActivityMainBinding
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding
    private val client = OkHttpClient()

    companion object {
        // https://openweathermap.org 에서 발급받은 키를 넣는다
        private const val API_KEY = "API Key"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.fetchButton.setOnClickListener { fetch() }
        ui.cityInput.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_SEARCH) { fetch(); true } else false
        }
    }

    private fun fetch() {
        val city = ui.cityInput.text.toString().trim()
        if (city.isEmpty()) { ui.cityInput.error = "도시 이름을 입력하세요"; return }
        if (API_KEY == "API Key") { ui.weatherText.text = "MainActivity 의 API_KEY 에 발급받은 키를 넣어 주세요."; return }
        // 쿼리 값은 HttpUrl 빌더가 인코딩해 준다
        val url = "https://api.openweathermap.org/data/2.5/weather".toHttpUrl().newBuilder()
            .addQueryParameter("q", city)
            .addQueryParameter("appid", API_KEY)
            .addQueryParameter("units", "metric")
            .addQueryParameter("lang", "kr")
            .build()
        setLoading(true)
        client.newCall(Request.Builder().url(url).build()).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = runOnUiThread {
                setLoading(false)
                ui.weatherText.text = "날씨 정보를 가져오지 못했어요.\n인터넷 연결을 확인해 주세요."
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.use { if (it.isSuccessful) it.body?.string() else null }
                runOnUiThread {
                    setLoading(false)
                    if (body == null) {
                        ui.icon.setImageDrawable(null)
                        ui.weatherText.text = "'$city' 도시를 찾을 수 없어요."
                    } else show(JSONObject(body))
                }
            }
        })
    }

    private fun show(json: JSONObject) {
        val main = json.getJSONObject("main")
        val weather = json.getJSONArray("weather").getJSONObject(0)
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.KOREA).format(Date())
        ui.weatherText.text = buildString {
            appendLine("${json.optString("name")}  %.1f°C".format(main.getDouble("temp")))
            appendLine("체감 %.1f°C · 습도 %d%%".format(main.getDouble("feels_like"), main.getInt("humidity")))
            appendLine(weather.getString("description"))
            append("조회 시각 $time")
        }
        Glide.with(this).load("https://openweathermap.org/img/wn/${weather.getString("icon")}@4x.png").into(ui.icon)
    }

    private fun setLoading(on: Boolean) {
        ui.loading.isVisible = on
        ui.fetchButton.isEnabled = !on
    }
}
