package com.example.mp1401

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.mp1401.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var ui: ActivityMainBinding

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)

        ui.webView.settings.javaScriptEnabled = true
        ui.webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                ui.urlInput.setText(url)
                updateButtons()
            }
            override fun onPageFinished(view: WebView, url: String) = updateButtons()
        }
        ui.webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                ui.progress.progress = newProgress
                ui.progress.isVisible = newProgress < 100
            }
        }

        ui.goButton.setOnClickListener { open() }
        ui.urlInput.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_GO) { open(); true } else false
        }
        ui.backButton.setOnClickListener { if (ui.webView.canGoBack()) ui.webView.goBack() }
        ui.forwardButton.setOnClickListener { if (ui.webView.canGoForward()) ui.webView.goForward() }

        // 기기의 뒤로 가기: 웹 페이지 기록이 있으면 페이지를 되돌리고, 없으면 앱을 닫는다
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (ui.webView.canGoBack()) ui.webView.goBack()
                else { isEnabled = false; onBackPressedDispatcher.onBackPressed() }
            }
        })

        if (savedInstanceState != null) ui.webView.restoreState(savedInstanceState)
        updateButtons()
    }

    private fun open() {
        var url = ui.urlInput.text.toString().trim()
        if (url.isEmpty()) return
        if (!url.startsWith("http://") && !url.startsWith("https://")) url = "https://$url"
        ui.webView.loadUrl(url)
        ui.webView.requestFocus()
        getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(ui.urlInput.windowToken, 0)
    }

    private fun updateButtons() {
        ui.backButton.isEnabled = ui.webView.canGoBack()
        ui.backButton.alpha = if (ui.webView.canGoBack()) 1f else 0.35f
        ui.forwardButton.isEnabled = ui.webView.canGoForward()
        ui.forwardButton.alpha = if (ui.webView.canGoForward()) 1f else 0.35f
    }

    override fun onSaveInstanceState(outState: Bundle) {
        ui.webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }
}
