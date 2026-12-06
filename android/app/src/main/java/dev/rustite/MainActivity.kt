package dev.rustite

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity

/**
 * Rustite's first embedded Android browser.
 * Uses Android System WebView; it does not require a descriptor file.
 */
class MainActivity : ComponentActivity() {
    private lateinit var browser: WebView
    private lateinit var address: EditText
    private lateinit var progress: ProgressBar
    private lateinit var pageTitle: TextView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 8, 10, 0)
        }
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        toolbar.addView(Button(this).apply {
            text = "‹"
            contentDescription = "Back"
            setOnClickListener { if (browser.canGoBack()) browser.goBack() }
        })
        toolbar.addView(Button(this).apply {
            text = "⌂"
            contentDescription = "Home"
            setOnClickListener { browser.loadUrl(HOME_URL) }
        })
        address = EditText(this).apply {
            hint = "Search or enter website"
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_GO
            textSize = 15f
            setSelectAllOnFocus(false)
            setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_GO ||
                    (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                    navigate(address.text.toString())
                    true
                } else false
            }
        }
        toolbar.addView(address, LinearLayout.LayoutParams(0, 48, 1f))
        toolbar.addView(Button(this).apply {
            text = "↻"
            contentDescription = "Reload"
            setOnClickListener { browser.reload() }
        })
        root.addView(toolbar)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, 3))

        pageTitle = TextView(this).apply {
            text = "Rustite Browser"
            textSize = 12f
            setPadding(4, 3, 4, 3)
        }
        root.addView(pageTitle)

        browser = WebView(this)
        browser.settings.javaScriptEnabled = true
        browser.settings.domStorageEnabled = true
        browser.settings.loadsImagesAutomatically = true
        browser.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                pageTitle.text = title ?: "Rustite Browser"
            }
        }
        browser.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                return when (uri.scheme?.lowercase()) {
                    "http", "https" -> false
                    else -> true // Keep unsupported app/deep links from unexpectedly launching.
                }
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                address.setText(url.orEmpty())
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                address.setText(url.orEmpty())
            }
        }
        root.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        if (savedInstanceState != null) {
            browser.restoreState(savedInstanceState)
        } else {
            browser.loadUrl(HOME_URL)
        }
    }

    private fun navigate(input: String) {
        val text = input.trim()
        if (text.isEmpty()) return
        val candidate = if (text.contains(" ") || !text.contains(".") && !text.startsWith("http")) {
            "https://www.google.com/search?q=" + Uri.encode(text)
        } else if (text.startsWith("http://") || text.startsWith("https://")) {
            text
        } else {
            "https://$text"
        }
        browser.loadUrl(candidate)
        address.clearFocus()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        browser.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API, retained for broad device compatibility")
    override fun onBackPressed() {
        if (::browser.isInitialized && browser.canGoBack()) browser.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::browser.isInitialized) {
            browser.stopLoading()
            browser.destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val HOME_URL = "https://www.google.com"
    }
}
