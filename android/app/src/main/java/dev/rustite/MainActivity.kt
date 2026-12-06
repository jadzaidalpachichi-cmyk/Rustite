package dev.rustite

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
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
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity

/**
 * Rustite Android browser with a dark, neon-accented gaming-browser aesthetic.
 * Uses Android System WebView and opens directly into the web.
 */
class MainActivity : ComponentActivity() {
    private lateinit var browser: WebView
    private lateinit var address: EditText
    private lateinit var progress: ProgressBar
    private lateinit var pageTitle: TextView

    private val backgroundColor = Color.rgb(13, 14, 19)
    private val panelColor = Color.rgb(25, 27, 35)
    private val accentColor = Color.rgb(210, 65, 255)
    private val textColor = Color.rgb(245, 243, 250)
    private val mutedColor = Color.rgb(157, 158, 174)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        window.decorView.systemUiVisibility = 0

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(8))
            setBackgroundColor(backgroundColor)
        }

        // Brand header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(4), dp(2), dp(12))
        }
        val brand = TextView(this).apply {
            text = "RUSTITE"
            textSize = 21f
            letterSpacing = 0.12f
            setTextColor(textColor)
            typeface = android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD)
        }
        header.addView(brand)
        val browserTag = TextView(this).apply {
            text = "  /  BROWSER"
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(accentColor)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        header.addView(browserTag)
        val spacer = View(this)
        header.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
        val menuButton = makeButton("⋮", panelColor, textColor, 42).apply {
            contentDescription = "Browser menu"
            setOnClickListener { showBrowserMenu(it) }
        }
        header.addView(menuButton)
        root.addView(header)

        // Navigation controls and address field
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        toolbar.addView(makeButton("‹", panelColor, textColor, 42).apply {
            contentDescription = "Back"
            setOnClickListener { if (browser.canGoBack()) browser.goBack() }
        })
        toolbar.addView(makeButton("›", panelColor, textColor, 42).apply {
            contentDescription = "Forward"
            setOnClickListener { if (browser.canGoForward()) browser.goForward() }
        })

        address = EditText(this).apply {
            hint = "Search or enter website"
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_GO
            textSize = 14f
            setTextColor(textColor)
            setHintTextColor(mutedColor)
            setPadding(dp(14), 0, dp(10), 0)
            background = rounded(panelColor, 16)
            isSelectAllOnFocus = false
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_URI
            setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_GO ||
                    (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                    navigate(address.text.toString())
                    true
                } else false
            }
        }
        val addressParams = LinearLayout.LayoutParams(0, dp(46), 1f).apply {
            setMargins(dp(7), 0, dp(7), 0)
        }
        toolbar.addView(address, addressParams)
        toolbar.addView(makeButton("⌂", accentColor, Color.WHITE, 42).apply {
            contentDescription = "Home"
            setOnClickListener { browser.loadUrl(HOME_URL) }
        })
        root.addView(toolbar)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(accentColor)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(panelColor)
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, dp(3)).apply {
            topMargin = dp(9)
        })

        pageTitle = TextView(this).apply {
            text = "READY TO EXPLORE"
            textSize = 10f
            letterSpacing = 0.08f
            setTextColor(mutedColor)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(dp(3), dp(9), dp(3), dp(9))
        }
        root.addView(pageTitle)

        browser = WebView(this)
        browser.setBackgroundColor(Color.WHITE)
        browser.settings.javaScriptEnabled = true
        browser.settings.domStorageEnabled = true
        browser.settings.loadsImagesAutomatically = true
        browser.settings.allowFileAccess = false
        browser.settings.allowContentAccess = false
        browser.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                pageTitle.text = title?.uppercase()?.ifBlank { "RUSTITE BROWSER" } ?: "RUSTITE BROWSER"
            }
        }
        browser.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                return when (uri.scheme?.lowercase()) {
                    "http", "https" -> false
                    else -> true
                }
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                address.setText(url.orEmpty())
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                address.setText(url.orEmpty())
            }
        }
        root.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(2)
        })
        setContentView(root)

        if (savedInstanceState != null) {
            val restored = browser.restoreState(savedInstanceState)
            if (restored == null) browser.loadUrl(HOME_URL)
        } else {
            browser.loadUrl(HOME_URL)
        }
    }

    private fun makeButton(label: String, fill: Int, foreground: Int, size: Int): Button {
        return Button(this).apply {
            text = label
            textSize = if (label.length == 1) 23f else 14f
            setTextColor(foreground)
            isAllCaps = false
            minWidth = dp(size)
            minimumWidth = dp(size)
            minHeight = dp(size)
            minimumHeight = dp(size)
            setPadding(0, 0, 0, 0)
            background = rounded(fill, 14)
            stateListAnimator = null
        }
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun showBrowserMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add("Reload").setOnMenuItemClickListener {
            browser.reload()
            true
        }
        menu.menu.add("Home").setOnMenuItemClickListener {
            browser.loadUrl(HOME_URL)
            true
        }
        menu.menu.add("Find in page").setOnMenuItemClickListener {
            browser.showFindDialog(null, true)
            true
        }
        menu.menu.add("Share page").setOnMenuItemClickListener {
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, browser.url ?: HOME_URL)
            }
            startActivity(Intent.createChooser(share, "Share page"))
            true
        }
        menu.show()
    }

    private fun navigate(input: String) {
        val text = input.trim()
        if (text.isEmpty()) return
        val candidate = if (text.contains(" ") || (!text.contains(".") && !text.startsWith("http"))) {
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
        if (::browser.isInitialized) browser.saveState(outState)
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
