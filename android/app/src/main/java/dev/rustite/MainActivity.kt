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
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity

/** Rustite Android browser with a dark, neon-accented gaming-browser aesthetic. */
class MainActivity : ComponentActivity() {
    private lateinit var browser: WebView
    private lateinit var address: EditText
    private lateinit var progress: ProgressBar
    private lateinit var pageTitle: TextView
    private lateinit var tabRail: LinearLayout
    private val tabs = mutableListOf<TabState>()
    private var activeTab = 0
    private var tabsVisible = true
    private data class TabState(var url: String = "rustite://home", var title: String = "New tab")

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

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(4), dp(2), dp(12))
        }
        header.addView(TextView(this).apply {
            text = "RUSTITE"
            textSize = 21f
            letterSpacing = 0.12f
            setTextColor(textColor)
            typeface = android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD)
        })
        header.addView(TextView(this).apply {
            text = "  /  BROWSER"
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(accentColor)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        header.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        header.addView(makeButton("▥", panelColor, accentColor, 42).apply {
            contentDescription = "Show or hide side tabs"
            setOnClickListener { toggleTabs() }
        })
        header.addView(makeButton("⋮", panelColor, textColor, 42).apply {
            contentDescription = "Browser menu"
            setOnClickListener { showBrowserMenu(it) }
        })
        root.addView(header)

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
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
            setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_GO ||
                    (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                    navigate(address.text.toString())
                    true
                } else false
            }
        }
        toolbar.addView(address, LinearLayout.LayoutParams(0, dp(46), 1f).apply {
            setMargins(dp(7), 0, dp(7), 0)
        })
        toolbar.addView(makeButton("⌂", accentColor, Color.WHITE, 42).apply {
            contentDescription = "Home"
            setOnClickListener { loadHome() }
        })
        root.addView(toolbar)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(accentColor)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(panelColor)
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, dp(3)).apply { topMargin = dp(9) })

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

        val contentRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
        }
        tabRail = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(6), dp(4), dp(6))
            background = rounded(panelColor, 14)
        }
        val tabScroll = ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            addView(tabRail, FrameLayout.LayoutParams(-1, -2))
        }
        contentRow.addView(tabScroll, LinearLayout.LayoutParams(dp(62), -1).apply {
            rightMargin = dp(7)
        })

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
                val safeTitle = title?.ifBlank { "New tab" } ?: "New tab"
                pageTitle.text = safeTitle.uppercase()
                if (tabs.isNotEmpty()) {
                    tabs[activeTab].title = safeTitle
                    tabs[activeTab].url = browser.url?.let { if (it.startsWith(HOME_URL)) "rustite://home" else it } ?: tabs[activeTab].url
                    refreshTabRail()
                }
            }
        }
        browser.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                return uri.scheme?.lowercase() !in listOf("http", "https")
            }
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                address.setText(if (url?.startsWith(HOME_URL) == true) "rustite://home" else url.orEmpty())
                if (tabs.isNotEmpty()) tabs[activeTab].url = if (url?.startsWith(HOME_URL) == true) "rustite://home" else url.orEmpty()
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                address.setText(if (url?.startsWith(HOME_URL) == true) "rustite://home" else url.orEmpty())
                if (tabs.isNotEmpty()) {
                    tabs[activeTab].url = if (url?.startsWith(HOME_URL) == true) "rustite://home" else url.orEmpty()
                    refreshTabRail()
                }
            }
        }
        contentRow.addView(browser, LinearLayout.LayoutParams(0, -1, 1f))
        root.addView(contentRow, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(2) })
        setContentView(root)

        tabs.add(TabState())
        refreshTabRail()
        if (savedInstanceState != null) {
            if (browser.restoreState(savedInstanceState) == null) loadHome()
        } else loadHome()
    }

    private fun makeButton(label: String, fill: Int, foreground: Int, size: Int): Button =
        Button(this).apply {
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

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun showBrowserMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add("Reload").setOnMenuItemClickListener { browser.reload(); true }
        menu.menu.add("Home").setOnMenuItemClickListener { loadHome(); true }
        menu.menu.add("New tab").setOnMenuItemClickListener { addTab(); true }
        menu.menu.add(if (tabsVisible) "Hide side tabs" else "Show side tabs")
            .setOnMenuItemClickListener { toggleTabs(); true }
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

    private fun loadHome() {
        if (tabs.isNotEmpty()) {
            tabs[activeTab].url = "rustite://home"
            tabs[activeTab].title = "Rustite Home"
        }
        browser.loadDataWithBaseURL(HOME_URL, HOME_HTML, "text/html", "UTF-8", null)
        address.setText("rustite://home")
        pageTitle.text = "RUSTITE HOME"
    }

    private fun toggleTabs() {
        tabsVisible = !tabsVisible
        tabRail.visibility = if (tabsVisible) View.VISIBLE else View.GONE
    }

    private fun refreshTabRail() {
        if (!::tabRail.isInitialized) return
        tabRail.removeAllViews()
        tabs.forEachIndexed { index, tab ->
            val tabButton = makeButton((index + 1).toString(),
                if (index == activeTab) accentColor else backgroundColor, Color.WHITE, 48).apply {
                textSize = 16f
                contentDescription = "Tab ${index + 1}: ${tab.title}"
                setOnClickListener { switchTab(index) }
                setOnLongClickListener {
                    if (tabs.size > 1) closeTab(index)
                    true
                }
            }
            tabRail.addView(tabButton, LinearLayout.LayoutParams(-1, dp(48)).apply {
                bottomMargin = dp(7)
            })
        }
        tabRail.addView(makeButton("+", backgroundColor, accentColor, 48).apply {
            contentDescription = "New tab"
            setOnClickListener { addTab() }
        }, LinearLayout.LayoutParams(-1, dp(48)))
        tabRail.addView(TextView(this).apply {
            text = "HOLD\nTO\nCLOSE"
            textSize = 7f
            gravity = Gravity.CENTER
            setTextColor(mutedColor)
            setPadding(0, dp(8), 0, 0)
        })
    }

    private fun addTab() {
        tabs.add(TabState())
        activeTab = tabs.lastIndex
        refreshTabRail()
        loadHome()
    }

    private fun switchTab(index: Int) {
        if (index !in tabs.indices || index == activeTab) return
        tabs[activeTab].url = browser.url ?: tabs[activeTab].url
        activeTab = index
        refreshTabRail()
        val target = tabs[index].url
        if (target == "rustite://home" || target.isBlank()) loadHome() else browser.loadUrl(target)
    }

    private fun closeTab(index: Int) {
        if (tabs.size <= 1 || index !in tabs.indices) return
        tabs.removeAt(index)
        if (index < activeTab) activeTab--
        else if (index == activeTab) activeTab = minOf(index, tabs.lastIndex)
        refreshTabRail()
        val target = tabs[activeTab].url
        if (target == "rustite://home" || target.isBlank()) loadHome() else browser.loadUrl(target)
    }

    private fun navigate(input: String) {
        val text = input.trim()
        if (text.isEmpty()) return
        val candidate = if (text.contains(" ") || (!text.contains(".") && !text.startsWith("http"))) {
            "https://www.google.com/search?q=" + Uri.encode(text)
        } else if (text.startsWith("http://") || text.startsWith("https://")) text else "https://$text"
        tabs[activeTab].url = candidate
        tabs[activeTab].title = candidate
        refreshTabRail()
        browser.loadUrl(candidate)
        address.clearFocus()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::browser.isInitialized) browser.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API, retained for broad device compatibility")
    override fun onBackPressed() {
        if (::browser.isInitialized && browser.canGoBack()) browser.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::browser.isInitialized) {
            browser.stopLoading()
            browser.destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val HOME_URL = "https://rustite.local/"
        private val HOME_HTML = """
            <!doctype html>
            <html lang="en">
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <meta name="color-scheme" content="dark">
              <title>Rustite Home</title>
              <style>
                *{box-sizing:border-box} body{margin:0;min-height:100vh;background:radial-gradient(ellipse at 50% 0%,#332044 0%,#17151f 38%,#0d0e13 78%);color:#f5f3fa;font-family:Arial,sans-serif}
                .wrap{max-width:760px;margin:auto;padding:11vh 24px 48px}.brand{text-align:center;font-size:13px;letter-spacing:5px;color:#d241ff;font-weight:800}
                h1{text-align:center;font-size:clamp(38px,9vw,64px);letter-spacing:3px;margin:12px 0 4px;font-weight:900}
                .tag{text-align:center;color:#a7a2b4;font-size:13px;letter-spacing:2px;margin-bottom:38px}
                .search{display:flex;background:#211e2b;border:1px solid #70418b;border-radius:17px;padding:7px;box-shadow:0 0 28px #b52bff24}
                .search input{min-width:0;flex:1;background:transparent;border:0;outline:0;color:white;font-size:16px;padding:12px}
                .search button{border:0;border-radius:12px;background:#c52bf0;color:white;font-weight:800;padding:0 20px;font-size:14px}
                h2{font-size:11px;letter-spacing:3px;color:#aaa3b8;margin:38px 0 14px}
                .grid{display:grid;grid-template-columns:repeat(3,1fr);gap:12px}
                a.tile{display:flex;min-height:94px;flex-direction:column;justify-content:center;align-items:center;gap:10px;text-decoration:none;color:#f5f3fa;background:#1c1b25;border:1px solid #393044;border-radius:16px;font-size:13px;font-weight:700}
                .icon{font-size:25px;color:#db62ff}.tile:active{border-color:#d241ff;background:#292033}
                .foot{text-align:center;color:#777184;font-size:11px;letter-spacing:2px;margin-top:42px}
                @media(min-width:600px){.wrap{padding-top:13vh}.grid{grid-template-columns:repeat(3,1fr)}}
              </style>
            </head>
            <body><main class="wrap">
              <div class="brand">◈ RUSTITE BROWSER</div>
              <h1>LEVEL UP<br>YOUR WEB</h1>
              <div class="tag">YOUR SPACE. YOUR INTERNET.</div>
              <form class="search" action="https://www.google.com/search" method="get">
                <input name="q" type="search" placeholder="Search the web..." autocomplete="off" aria-label="Search the web">
                <button type="submit">SEARCH ↗</button>
              </form>
              <h2>QUICK ACCESS</h2>
              <section class="grid">
                <a class="tile" href="https://www.youtube.com"><span class="icon">▶</span>YouTube</a>
                <a class="tile" href="https://www.twitch.tv"><span class="icon">◉</span>Twitch</a>
                <a class="tile" href="https://discord.com"><span class="icon">◈</span>Discord</a>
                <a class="tile" href="https://www.reddit.com"><span class="icon">◎</span>Reddit</a>
                <a class="tile" href="https://github.com"><span class="icon">⌘</span>GitHub</a>
                <a class="tile" href="https://www.wikipedia.org"><span class="icon">✦</span>Wikipedia</a>
              </section>
              <div class="foot">BUILT FOR THE OPEN WEB · RUSTITE</div>
            </main></body></html>
        """.trimIndent()
    }
}
