package dev.rustite

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
        }
        val title = TextView(this).apply {
            text = "Rustite for Android"
            textSize = 28f
        }
        status = TextView(this).apply {
            text = "Open a .rustite.html app descriptor to launch a packaged Rustite app."
            textSize = 18f
            setPadding(0, 24, 0, 24)
        }
        val open = Button(this).apply {
            text = "Choose Rustite app"
            minHeight = 56
            setOnClickListener {
                val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    type = "*/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                startActivityForResult(pick, PICK_DESCRIPTOR)
            }
        }
        root.addView(title)
        root.addView(status)
        root.addView(open)
        setContentView(root)
        if (intent?.action == Intent.ACTION_VIEW) intent.data?.let(::openDescriptor)
    }

    @Deprecated("Use Activity Result APIs in a later iteration")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_DESCRIPTOR && resultCode == RESULT_OK) {
            data?.data?.let(::openDescriptor)
        }
    }

    private fun openDescriptor(uri: Uri) {
        try {
            contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                val fields = reader.readLines()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
                    .associate {
                        val parts = it.split("=", limit = 2)
                        parts[0].trim().lowercase() to parts[1].trim().trim('"')
                    }
                val appName = fields["name"] ?: uri.lastPathSegment ?: "Rustite app"
                val language = fields["language"]?.lowercase()
                val entry = fields["entry"]
                status.text = "$appName\nLanguage: ${language ?: "not specified"}\nEntry: ${entry ?: "not specified"}\n\nAndroid launcher shell is active. Apps must be packaged with their Android runtime; arbitrary source files cannot be compiled or executed directly on-device."
            }
        } catch (e: Exception) {
            status.text = "Could not read descriptor: ${e.message}"
        }
    }

    companion object { private const val PICK_DESCRIPTOR = 41 }
}
