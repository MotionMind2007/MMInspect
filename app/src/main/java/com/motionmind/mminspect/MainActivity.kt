package com.motionmind.mminspect

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var progressBar: ProgressBar
    private val consoleLogsList = ArrayList<String>()

    private lateinit var liveInspectorPanel: LinearLayout
    private lateinit var tvPanelTitle: TextView
    private lateinit var tvPanelContent: TextView
    private lateinit var btnPanelClear: ImageButton // 🎯 Updated to ImageButton
    private lateinit var btnPanelClose: ImageButton // 🎯 Updated to ImageButton

    private var isConsoleOpen = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)
        progressBar = findViewById(R.id.progressBar)
        val etUrl = findViewById<EditText>(R.id.etUrl)
        val btnMenu = findViewById<ImageButton>(R.id.btnMenu)
        val btnRefresh = findViewById<ImageButton>(R.id.btnRefresh) // 🎯 Updated to ImageButton

        liveInspectorPanel = findViewById(R.id.liveInspectorPanel)
        tvPanelTitle = findViewById(R.id.tvPanelTitle)
        tvPanelContent = findViewById(R.id.tvPanelContent)
        btnPanelClear = findViewById(R.id.btnPanelClear)
        btnPanelClose = findViewById(R.id.btnPanelClose)

        // Standard WebView configurations
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
        webView.addJavascriptInterface(MyJavaScriptInterface(), "AndroidBridge")
        webView.clearCache(true)

        // WebViewClient
        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                clearAllConsoleLogs()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (url != null) {
                    runOnUiThread {
                        etUrl.setText(url)
                    }
                }
                swipeRefreshLayout.isRefreshing = false
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                view?.loadUrl(request?.url.toString())
                return true
            }
            override fun onReceivedSslError(view: WebView?, handler: android.webkit.SslErrorHandler?, error: android.net.http.SslError?) {
                handler?.proceed()
            }
        }

        // WebChromeClient
        webView.webChromeClient = object : android.webkit.WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                runOnUiThread {
                    if (newProgress < 100) {
                        progressBar.visibility = View.VISIBLE
                        progressBar.progress = newProgress
                    } else {
                        progressBar.visibility = View.GONE
                    }
                }
            }

            override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                if (consoleMessage != null) {
                    val formattedLog = "[${consoleMessage.messageLevel()}] ${consoleMessage.message()}\n"
                    consoleLogsList.add(formattedLog)

                    if (isConsoleOpen) {
                        runOnUiThread {
                            tvPanelContent.append(formattedLog)
                        }
                    }
                }
                return true
            }
        }

        webView.loadUrl(etUrl.text.toString())

        swipeRefreshLayout.setOnRefreshListener {
            webView.reload()
        }

        btnRefresh.setOnClickListener {
            swipeRefreshLayout.isRefreshing = true
            webView.reload()
        }

        etUrl.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                val url = etUrl.text.toString()
                if (url.isNotEmpty()) {
                    webView.loadUrl(url)

                    etUrl.clearFocus()

                    val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
                    imm.hideSoftInputFromWindow(etUrl.windowToken, 0)
                }
                true
            } else {
                false
            }
        }

        btnMenu.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add(0, 1, 0, "Console")
            popup.menu.add(0, 2, 1, "Source Code")

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> {
                        val javaStyleLogs = if (consoleLogsList.isEmpty()) "No console logs captured yet.\n" else consoleLogsList.joinToString(separator = "")
                        showEmbeddedPanel("Console Logs", javaStyleLogs)
                        true
                    }
                    2 -> {
                        webView.evaluateJavascript(
                            "javascript:window.AndroidBridge.showSourceCode(document.documentElement.outerHTML);",
                            null
                        )
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        btnPanelClear.setOnClickListener {
            clearAllConsoleLogs()
        }

        btnPanelClose.setOnClickListener {
            liveInspectorPanel.visibility = View.GONE
            isConsoleOpen = false
        }

        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (liveInspectorPanel.visibility == View.VISIBLE) {
                    liveInspectorPanel.visibility = View.GONE
                    isConsoleOpen = false
                } else if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun clearAllConsoleLogs() {
        consoleLogsList.clear()
        runOnUiThread {
            tvPanelContent.text = "No console logs captured yet.\n"
        }
    }

    private fun showEmbeddedPanel(title: String, defaultContent: String) {
        tvPanelTitle.text = title
        liveInspectorPanel.visibility = View.VISIBLE

        if (title == "Source Code") {
            isConsoleOpen = false
            btnPanelClear.visibility = View.GONE

            val formattedHtmlCode = formatHtmlWithNoWrap(defaultContent)
            tvPanelContent.text = formattedHtmlCode
            tvPanelContent.setTextColor(android.graphics.Color.parseColor("#0040FF"))
        } else {
            isConsoleOpen = true
            btnPanelClear.visibility = View.VISIBLE

            tvPanelContent.text = defaultContent
            tvPanelContent.setTextColor(android.graphics.Color.BLACK)
        }
    }

    inner class MyJavaScriptInterface {
        @android.webkit.JavascriptInterface
        fun showSourceCode(html: String) {
            runOnUiThread {
                showEmbeddedPanel("Source Code", html)
            }
        }
    }

    private fun formatHtmlWithNoWrap(rawHtml: String): String {
        val sb = StringBuilder()
        var indent = 0
        var i = 0
        while (i < rawHtml.length) {
            if (rawHtml[i] == '<') {
                if (i + 1 < rawHtml.length && rawHtml[i + 1] == '/') {
                    indent--
                    sb.append("\n").append("  ".repeat(maxOf(0, indent)))
                } else {
                    sb.append("\n").append("  ".repeat(maxOf(0, indent)))
                    if (i + 1 < rawHtml.length && rawHtml[i + 1] != '!' && !rawHtml.startsWith("<input", i) && !rawHtml.startsWith("<img", i)) {
                        indent++
                    }
                }
            }
            sb.append(rawHtml[i])
            i++
        }
        return sb.toString().trim()
    }
}