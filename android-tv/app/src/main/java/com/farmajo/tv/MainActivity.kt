package com.farmajo.tv

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var assetLoader: WebViewAssetLoader
    private val screens = arrayOf("Экран 1", "Экран 2", "Шашлычная")
    private val screenIds = arrayOf("screen1", "screen2", "screen3")
    private val prefs by lazy { getSharedPreferences("farmajo_tv", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUi()

        assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        webView = WebView(this)
        webView.setBackgroundColor(android.graphics.Color.BLACK)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.settings.allowFileAccess = false
        webView.settings.allowContentAccess = false
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ) = assetLoader.shouldInterceptRequest(request.url)
        }
        setContentView(webView)

        if (prefs.getBoolean("screen_selected", false)) {
            openScreen(prefs.getString("screen_id", "screen1") ?: "screen1")
        } else {
            showScreenPicker()
        }
    }

    private fun openScreen(id: String) {
        val safeId = if (screenIds.contains(id)) id else "screen1"
        prefs.edit().putString("screen_id", safeId).putBoolean("screen_selected", true).apply()
        webView.loadUrl("https://appassets.androidplatform.net/screen.html?id=$safeId")
    }

    private fun showScreenPicker() {
        val selected = screenIds.indexOf(prefs.getString("screen_id", "screen1")).coerceAtLeast(0)
        AlertDialog.Builder(this)
            .setTitle("Выберите экран FARMAJO")
            .setSingleChoiceItems(screens, selected) { dialog, which ->
                dialog.dismiss()
                openScreen(screenIds[which])
            }
            .setCancelable(false)
            .show()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_MENU || keyCode == KeyEvent.KEYCODE_SETTINGS) {
            showScreenPicker()
            return true
        }
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            showScreenPicker()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun hideSystemUi() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUi()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }
}
